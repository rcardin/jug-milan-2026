# Speaker script

Flights, Failures and Forks. JUG Milan, 19 November 2026.

Total: 50 minutes of content, 10 minutes of questions.

## Before the talk

1. `sdk env` in the repository. `java -version` must show 27.
2. `git checkout step-0-start`, then `mvn -q compile`.
3. IntelliJ IDEA: Catppuccin Mocha theme, presentation mode, font size 22 or more.
   Language level: "27 (Preview)". Run `Main` one time to make the run configuration.
4. One terminal in the repository directory, large font, for `bin/thread-tree`.
5. Open `slides/slides.html` in the browser, full screen.
6. Test the contrast on the projector. If it is weak, add `class: latte` to the front matter
   of `slides/slides.md`, build again, and set a light theme in IntelliJ IDEA.
7. Disable notifications. Connect the power supply.

If a step fails on stage, do `git stash` and `git checkout <next tag>`. Each tag compiles and runs.

| Tag | State of the code |
|---|---|
| `step-0-start` | The `ExecutorService` version. The port returns `Money` |
| `step-3-model` | `ProviderResponse`, `SearchOutcome`, the port returns `ProviderResponse` |
| `step-5-first-scope` | `SearchFlightsService` with `StructuredTaskScope.open()` |
| `step-6-timeout` | Scope name and time limit in the configuration |
| `step-8-joiner` | `CollectResponses`, no `ExecutionException` |
| `step-9-no-leak` | `Main` runs the "user gives up" demo |
| `extra-good-enough` | Optional: `onComplete` stops the search at a good price |

## Timing

| # | Step | Mode | Minutes | Clock at the end |
|---|---|---|---|---|
| 1 | Title, the problem | slides 1 to 2 | 3 | 0:03 |
| 2 | Leak demo | run | 4 | 0:07 |
| 3 | The model | live | 8 | 0:15 |
| 4 | Virtual threads, structured concurrency | slides 9 to 12 | 3 | 0:18 |
| 5 | The first scope | live | 8 | 0:26 |
| 6 | Time limit, interruption, thread dump | live | 11 | 0:37 |
| 7 | Inside the Joiner | slides 17 to 19 | 3 | 0:40 |
| 8 | Our own Joiner | live | 8 | 0:48 |
| 9 | No leak, history, links | run and slides | 2 | 0:50 |

If the clock shows more than 0:28 at the end of step 5, skip slide 17 (the sequence diagram).
If the clock shows less than 0:46 at the end of step 8, show `extra-good-enough`.

## Step 1. The problem (3 minutes)

Slides 1 and 2.

- "We sell flights. One search, five airlines, the best price."
- "We ask all of them at the same time. Who has code like this in production?"
- "Three things go wrong: one airline fails, one hangs, the user closes the browser."

## Step 2. The leak demo (4 minutes)

Slide 3, then IntelliJ IDEA. Tag `step-0-start`.

1. Open `LegacySearchFlightsService`. Read it aloud: one shared executor, one `Future` for each airline,
   `get` in a loop. "This code is not bad. We all wrote it."
2. Open `Scenarios.oneDown()`: Lufthansa fails after 300 ms.
3. Run `Main`. Point at the log:
   - 319 ms: the request failed.
   - 616 ms and 817 ms: KLM and Emirates answer. **Nobody waits for them.**
4. In `Main`, comment `Stage.run` and uncomment `Stage.userGivesUpAfter`. Run.
   - 250 ms: the user gives up.
   - Then all five airlines continue to answer.
5. Slide 4. "The code says: these five calls are one unit. The runtime does not know it."

Do not try `bin/thread-tree` here. The program ends too fast.

## Step 3. The model (8 minutes)

Slides 5 and 6, then IntelliJ IDEA.

1. Open `FindOfferPort`. "It returns `Money`. Or it throws. The signature does not tell the truth."
2. Make `domain/ProviderResponse.java`. Type:

   ```java
   public sealed interface ProviderResponse {
     record Offer(Airline airline, Money price) implements ProviderResponse {}
     record SoldOut(Airline airline) implements ProviderResponse {}
     record NoAnswer(Airline airline) implements ProviderResponse {}
   }
   ```

   Say: "Service down and too slow are two causes of one business fact: no answer."
   Say: "Who makes a `NoAnswer`? Not the airline. We will see."
3. In `FindOfferPort`, change the return type to `ProviderResponse`.
4. In `FakeAirlineRepository`, change the return type and two lines:
   `case OFFER -> new Offer(airline, price);` and `case SOLD_OUT -> new SoldOut(airline);`.
   Delete `SoldOutException`. "Sold out is not an error. It is an answer."
5. Make `domain/SearchOutcome.java`. Type the two records, then `of`:

   ```java
   static SearchOutcome of(List<ProviderResponse> responses) {
     return responses.stream()
         .flatMap(response -> switch (response) {
           case Offer offer -> Stream.of(offer);
           case SoldOut _, NoAnswer _ -> Stream.empty();
         })
         .min(Comparator.comparing(Offer::price))
         .<SearchOutcome>map(best -> new BestOffer(best, responses))
         .orElseGet(() -> new NoOffer(responses));
   }
   ```

6. Delete `NoAnswer _` from the `case`. Show the compiler error. Put it back.
7. Run `Main`. The legacy service compiles with no change and now prints `Offer` and `SoldOut`.
8. Slide 8. "A failure is still an exception. Keep this in mind."

Tag after this step: `step-3-model`.

## Step 4. Virtual threads and structured concurrency (3 minutes)

Slides 9 to 12.

- Virtual threads: 40 seconds. "Cheap threads solve the cost. They do not solve the structure."
- The rule: "All the subtasks must complete before the main task continues."
- The diagram: the bars of the airlines are inside the box of the scope. KLM is the long red bar.
- The API slide: "A block of code is the lifetime of the threads. As it is for variables."

## Step 5. The first scope (8 minutes)

Slide 13, then IntelliJ IDEA.

1. Make `service/SearchFlightsUseCase.java`:

   ```java
   SearchOutcome search(Route route) throws InterruptedException, ExecutionException;
   ```

2. Make `service/SearchFlightsService.java`. Constructor with `List<FindOfferPort> providers`. Then:

   ```java
   try (var scope = StructuredTaskScope.open()) {
     var subtasks = providers.stream()
         .map(provider -> scope.fork(() -> provider.findOffer(route)))
         .toList();

     scope.join();

     var responses = subtasks.stream().map(Subtask::get).toList();
     return SearchOutcome.of(responses);
   }
   ```

   While you type: "`fork` starts a virtual thread. `join` waits for all of them as a unit.
   `Subtask.get` is legal only after `join`."
3. In `Main`: `new SearchFlightsService(Scenarios.allGood())` and
   `Stage.run(() -> show(service.search(MILAN_TOKYO)));`. Run. `BestOffer`, KLM, 495.
4. Change to `Scenarios.oneDown()`. Run. Point at the log:
   - Lufthansa answers `DOWN`.
   - **KLM and Emirates are interrupted** in the same millisecond.
   - "Is anybody still working?" No.
5. Point at the stack trace: `SearchFlightsService.search` at the line of `join()`, then
   `Caused by` with `FakeAirlineRepository.findOffer`. "One trace, two threads, one story."
6. "`join` throws `ExecutionException`. It is the same type as `Future.get`. It is checked."

Tag after this step: `step-5-first-scope`.

## Step 6. Time limit, interruption, thread dump (11 minutes)

Slide 14 (interruption), slide 15, then IntelliJ IDEA.

1. Slide 14. Open `FakeAirlineRepository` and show the `catch (InterruptedException e)` that throws again.
   "If you swallow this exception, `close` waits. You will see where."
2. In `Main`, change to `Scenarios.oneHangs()`. Run. The program does not end.
3. In the terminal: `bin/thread-tree`. Read the tree aloud:
   `main` waits in `join`, and below it one virtual thread sleeps in `findOffer`.
   "With the executor, this is a flat list. Here each thread has a parent."
4. Stop the program. In `SearchFlightsService`, add a `Duration timeout` field and constructor parameter. Change `open`:

   ```java
   try (var scope = StructuredTaskScope.open(
       config -> config.withName("flight-search").withTimeout(timeout))) {
   ```

5. In `Main`: `new SearchFlightsService(Scenarios.oneHangs(), Duration.ofSeconds(1))`. Run.
   - 1002 ms: KLM is interrupted.
   - `ExecutionException`, cause `CancelledByTimeoutException`.
   - "The clock starts when the scope opens, not at the first fork."
6. In `Main`, comment `Stage.run` and uncomment `Stage.userGivesUpAfter`. Run.
   - 250 ms: the user gives up. All the airlines are interrupted. The request was cancelled.
   - "`join` threw `InterruptedException`. `close` cancelled the subtasks. We wrote no code for this."
7. Put `Stage.run` back.
8. Slide 16 (the thread dump), 20 seconds.

Tag after this step: `step-6-timeout`.

## Step 7. Inside the Joiner (3 minutes)

Slides 17 to 19.

- Slide 17: "`onFork` runs on the owner thread. `onComplete` runs on the thread of the subtask.
  `result` or `timeout` runs on the owner thread, inside `join`."
- Slide 18: the four joiners that the JDK gives. "The scope is the lifetime. The Joiner is the policy."
- Slide 19: "One bad airline and the user gets no price. The model has a name for this: `NoAnswer`.
  The Joiner is the place where a thread state can become a value."

## Step 8. Our own Joiner (8 minutes)

Slide 20, then IntelliJ IDEA.

1. Make `service/CollectResponses.java`. Start with the declaration and stop to read it:

   ```java
   class CollectResponses
       implements Joiner<ProviderResponse, List<ProviderResponse>, RuntimeException> {
   ```

   "Subtasks give a `ProviderResponse`. `join` gives a list of them. And `join` throws nothing checked."
2. Fields and constructor: `List<Airline> airlines`, `List<Subtask<ProviderResponse>> subtasks`.
3. `onFork`: add the subtask, return `false`. "`true` cancels the scope."
4. The private method `responses()` with the `switch`:

   ```java
   responses.add(switch (subtask.state()) {
     case SUCCESS -> subtask.get();
     case FAILED, UNAVAILABLE -> new NoAnswer(airline);
   });
   ```

   "`UNAVAILABLE` is the name in the JDK for a subtask that did not complete. Here is who makes a `NoAnswer`."
5. `result()` and `timeout()` return `responses()`. "In JDK 27 a Joiner decides what a time limit is. For us it is a usual result."
6. In `SearchFlightsService`: compute `airlines`, pass `new CollectResponses(airlines)` to `open`,
   replace the stream with `providers.forEach(...)`, return `SearchOutcome.of(scope.join())`.
7. **Delete `ExecutionException`** from the service and from `SearchFlightsUseCase`. Stop for one second. This is the moment.
8. In `Main`: `Scenarios.oneDownAndOneHangs()`. Run.
   `BestOffer`, ITA, 540, with `NoAnswer(Lufthansa)` and `NoAnswer(KLM)`. In one second.
9. Slide 21.

Tag after this step: `step-8-joiner`.

## Step 9. No leak, history, links (2 minutes)

1. Slide 22. In `Main`, uncomment `Stage.userGivesUpAfter`. Run. Compare with the first demo: nobody is still working.
2. Slide 23, 30 seconds. "Seven previews. Final in JDK 28 with this API. The exception design changed many times. Our `NoAnswer` did not."
3. Slide 24. Read the two sentences of the quote.
4. Slide 25. Questions.

## Optional: stop at a good price

Tag `extra-good-enough`. Three lines in `CollectResponses`:

```java
@Override
public boolean onComplete(Subtask<ProviderResponse> subtask) {
  return subtask.state() == State.SUCCESS
      && subtask.get() instanceof Offer offer
      && offer.price().compareTo(goodEnough) <= 0;
}
```

Run with `Scenarios.allGood()`. KLM gives 495 at 600 ms, Emirates is interrupted, and the result has `NoAnswer(Emirates)`.
"`onComplete` runs on the thread of the subtask. It reads only its own subtask, so it needs no lock."
