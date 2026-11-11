---
marp: true
theme: catppuccin
paginate: true
footer: 'Flights, Failures and Forks · JUG Milan · 19 November 2026'
---

<!-- _class: title -->
<!-- _paginate: false -->
<!-- _footer: '' -->

# Flights, Failures and Forks

## Structured Concurrency and Algebraic Data Types in Java

Riccardo Cardin · JUG Milan · 19 November 2026

---

# One search, five airlines

```java
SearchOutcome search(Route route)   // Milan to Tokyo, the best price, please
```

Ask all the airlines **at the same time**. Easy.

Then:

- one airline **fails**
- one airline **hangs**
- the user **gives up**

<!--
Start with the question to the room: who has code like this in production?
Do not explain the solution here. Go to the demo fast.
-->

---

<!-- _class: live -->

# Demo: the code that we all wrote

`ExecutorService`, one `Future` for each airline

<!--
Tag: step-0-start. Run Main two times.
Run 1: Stage.run. Lufthansa fails. KLM and Emirates answer after the failure.
Run 2: Stage.userGivesUpAfter. All five airlines continue to work.
Then bin/thread-tree is NOT possible here (the JVM is too fast). Do not try it.
-->

---

# What we saw

- The request was **over**. The threads were **not**.
- The failure of one task did not stop the other tasks.
- The cancellation of the request did not stop anything.

> The code says "these five calls are one unit of work".
> The runtime does not know it.

We have two problems: **what can happen**, and **who waits for whom**.

---

<!-- _class: part -->

# 1. Model what can happen

Records, sealed interfaces, exhaustive `switch`

---

# Algebraic data types in one slide

<div class="cols">
<div>

### Product type: AND

```java
record Offer(Airline airline,
             Money price) {}
```

An offer has an airline **and** a price.

</div>
<div>

### Sum type: OR

```java
sealed interface ProviderResponse {
  record Offer(...)    ...
  record SoldOut(...)  ...
  record NoAnswer(...) ...
}
```

A response is an offer **or** sold out **or** no answer.

</div>
</div>

---

<!-- _class: live -->

# Live: the model

`ProviderResponse` · `SearchOutcome` · a `switch` that the compiler checks

<!--
Type ProviderResponse and SearchOutcome. Change the port and the fake repository.
Write SearchOutcome.of with the switch. Remove NoAnswer from the case to show the compiler error.
Say: "Who makes a NoAnswer? Not the airline. We will see."
Tag after this step: step-3-model.
-->

---

# The compiler is the reviewer

```java
.flatMap(response -> switch (response) {
  case Offer offer           -> Stream.of(offer);
  case SoldOut _, NoAnswer _ -> Stream.empty();
})
```

- No `default`. Add a fourth case tomorrow and this code **does not compile**.
- "Service down" and "too slow" are two causes of one business fact: *no answer*.
- But today a failure is an **exception**, not a `NoAnswer`. Keep this in mind.

---

<!-- _class: part -->

# 2. Make the runtime respect the model

Scopes, subtasks, cancellation

---

# Virtual threads in one slide

- A virtual thread is a `java.lang.Thread` that the **JDK** schedules, not the OS.
- When it blocks, it releases its carrier thread. Blocking is **cheap**.
- You can have one thread for each task. Thousands. Millions.

```java
Thread.ofVirtual().start(() -> airline.findOffer(route));
```

Cheap threads solve the cost. They do **not** solve the structure.

---

# Structured concurrency

> All the subtasks must complete before the main task continues.

![w:1000](img/task-tree.svg)

---

# The shape of the API

```java
try (var scope = StructuredTaskScope.open()) {       // the scope starts

  var ita = scope.fork(() -> ita.findOffer(route));  // one virtual thread
  var klm = scope.fork(() -> klm.findOffer(route));  // one more

  scope.join();                                      // wait for ALL, as a unit

  return best(ita.get(), klm.get());
}                                                    // nothing is left running
```

A block of code is the lifetime of the threads. As it is for variables.

<span class="small">Preview API in JDK 27: compile and run with `--enable-preview`</span>

---

<!-- _class: live -->

# Live: the first scope

`open` · `fork` · `join` · and one airline that fails

<!--
Write SearchFlightsUseCase and SearchFlightsService. Change Main to use it.
Run with Scenarios.oneDown(). Show the log: KLM and Emirates are interrupted.
Show the stack trace: the line of join() in the parent, Caused by the line in the repository.
Tag after this step: step-5-first-scope.
-->

---

# Cancellation is interruption

- The scope cancels a subtask with `Thread.interrupt()`. There is no new mechanism.
- A blocking call on a virtual thread throws `InterruptedException`.
- Thus: **never swallow** `InterruptedException`.

```java
try {
  Thread.sleep(delay);
} catch (InterruptedException e) {
  log("interrupted");
  throw e;                      // let the scope see it
}
```

If a subtask ignores the interrupt, `close()` waits. This is a feature: you see the thread that is stuck.

---

<!-- _class: live -->

# Live: time runs out

A time limit · the user gives up · the thread dump

<!--
1. Scenarios.oneHangs(). Run. The program hangs. In a terminal: bin/thread-tree. Show the tree.
2. Add config.withName("flight-search").withTimeout(timeout). Run. ExecutionException, cause CancelledByTimeoutException.
3. Change Main to Stage.userGivesUpAfter. Run. All the airlines are interrupted.
Tag after this step: step-6-timeout.
-->

---

# The thread dump has a tree

```text
$ jcmd <pid> Thread.dump_to_file -format=json threads.json
```

```text
main (#3)  waits in StructuredTaskScopeImpl.join, at SearchFlightsService.search
  scope flight-search
    virtual-29 (#29)  waits in Thread.sleep, at FakeAirlineRepository.findOffer
```

With `ExecutorService` the dump is a flat list of threads.
With a scope, each thread has a **parent**.

---

# Inside: who calls the Joiner

![w:1000](img/joiner.svg)

---

# The Joiner is the policy

| Joiner | `join()` returns | When a subtask fails |
|---|---|---|
| `awaitAllSuccessfulOrThrow()` *(default)* | nothing | cancel, throw |
| `allSuccessfulOrThrow()` | `List<T>` | cancel, throw |
| `anySuccessfulOrThrow()` | the first `T` | continue |
| `allUntil(predicate)` | `List<Subtask<T>>` | you decide |

```java
interface Joiner<T, R, R_X extends Throwable> {
  boolean onFork(Subtask<T> subtask);
  boolean onComplete(Subtask<T> subtask);
  R result()  throws R_X;
  R timeout() throws R_X;
}
```

---

# Where we are

```java
SearchOutcome search(Route route)
    throws InterruptedException, ExecutionException;
```

- An airline that fails is an `ExecutionException`.
- An airline that is too slow is an `ExecutionException`.
- One bad airline and the user gets **no price**.

But the model has a name for this: `NoAnswer`. Nobody makes it.

**The Joiner is the place where a thread state can become a value.**

---

<!-- _class: live -->

# Live: our own Joiner

`Joiner<ProviderResponse, List<ProviderResponse>, RuntimeException>`

<!--
Write CollectResponses. Use it in the service. Delete ExecutionException from the service and from the use case.
Run with Scenarios.oneDownAndOneHangs(). Show BestOffer with two NoAnswer.
Tag after this step: step-8-joiner.
-->

---

# Types and scope meet here

```java
responses.add(switch (subtask.state()) {
  case SUCCESS             -> subtask.get();
  case FAILED, UNAVAILABLE -> new NoAnswer(airline);
});
```

```java
try (var scope = StructuredTaskScope.open(
    new CollectResponses(airlines),
    config -> config.withName("flight-search").withTimeout(timeout))) {

  providers.forEach(provider -> scope.fork(() -> provider.findOffer(route)));
  return SearchOutcome.of(scope.join());   // no catch: R_X is RuntimeException
}
```

---

<!-- _class: live -->

# Demo: the user gives up, again

The same scenario as the first demo

<!--
Change Main to Stage.userGivesUpAfter. Run. Each airline is interrupted. Nobody is still working.
Tag: step-9-no-leak.
If there is time: tag extra-good-enough, onComplete returns true when the price is good enough.
-->

---

# A long road to a small API

| JDK | Status |
|---|---|
| 19 | Incubator |
| 21 | First preview |
| 25 | Fifth preview: `open()` and the `Joiner` |
| 27 | Seventh preview: `ExecutionException`, `Joiner<T, R, R_X>` |
| 28 | Final, with the API of JDK 27 *(JEP 543, March 2027)* |

The exception design changed many times. Our `NoAnswer` did not.

---

# What to take home

- **Model what can happen** with records and sealed interfaces.
  The compiler finds the case that you forgot.
- **Let a block of code own its threads.**
  When the block ends, nothing is left running.
- **Join the two in a Joiner.**
  Failures that you expect are values. Exceptions are for the others.

> Types make illegal states unrepresentable.
> Scope makes leaked threads impossible.

---

# Links

- The code and the slides: [github.com/rcardin/jug-milan-2026](https://github.com/rcardin/jug-milan-2026)
- [Algebraic Data Types in Java](https://rockthejvm.com/articles/algebraic-data-types-in-java), Rock the JVM
- [Structured Concurrency in JDK 25](https://rockthejvm.com/articles/structured-concurrency-jdk-25), Rock the JVM
  <span class="small">(JDK 25 API: some names are different in JDK 27)</span>
- "Structured Concurrency Looms", Alan Bateman and Viktor Klang, Devoxx
- JEP 533: Structured Concurrency (Seventh Preview)

# Thank you. Questions?
