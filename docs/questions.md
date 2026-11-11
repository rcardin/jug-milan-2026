# Probable questions and answers

Each answer that has the mark **(verified)** comes from a test on Temurin 27+35 or from `javap` on that JDK.
The other answers come from the Devoxx talk "Structured Concurrency Looms" or from the JEP texts. Check them before the talk if you want to say them with full confidence.

## About the Joiner

**Why do you write a Joiner? `allUntil(s -> false)` with a time limit gives the same subtasks.**

It gives `List<Subtask<T>>`, and then the domain code must read thread states. Our Joiner gives `List<ProviderResponse>`. The caller sees only the model. The change from state to value is in one place, and it has a name.

**The Devoxx speakers said: keep the Joiner for the tasks and not for the business logic. Does your Joiner obey this?**

Yes. The Joiner only changes "failed" and "not complete" into `NoAnswer`. The selection of the best price is in `SearchOutcome.of`, outside the Joiner.

**Is the Joiner safe for threads? It uses an `ArrayList`.**

`onFork`, `result` and `timeout` run on the owner thread. We do not override `onComplete`, thus no subtask thread touches the list. In the optional step, `onComplete` reads only its own subtask.

**Can I use a Joiner two times?**

No. A Joiner has state for one scope. Make a new one for each `open`.

**How do you know which airline owns a subtask?**

The Joiner gets the airlines in the same order as the calls to `fork`. One method owns the list, makes the Joiner and forks in a loop, so the order is correct by construction. A `Subtask` that did not complete has no value, so the airline cannot come from the subtask.

**You lose the cause of the failure. How do I debug?**

Correct, and it is a decision. The business needs only "no answer". For operations, log `subtask.exception()` in the Joiner, or add a field to `NoAnswer`. You can also split `NoAnswer` into two records later. The compiler then shows each `switch` that you must update.

## About the API

**Why is it still a preview after so many releases?**

Exception handling was the hardest part, as the JDK architects said at Devoxx. JDK 27 changed it again: `join` now throws the checked `ExecutionException` **(verified)**. JEP 543 proposes the final API for JDK 28 with no change from JDK 27.

**What does `join` throw in JDK 27?**

With the default joiners: `ExecutionException`, and the cause is the exception of the subtask. On a time limit: `ExecutionException` with cause `StructuredTaskScope.CancelledByTimeoutException`. With a custom Joiner: the type `R_X` that the Joiner declares. All of them can throw `InterruptedException` **(verified)**.

**When does the time limit start?**

When the scope opens, not at the first `fork`.

**What happens if a subtask ignores the interrupt?**

`close` waits until the subtask ends. There is no force stop in Java. The thread dump shows the thread that is stuck. This is a reason to throw `InterruptedException` again and never swallow it.

**Can I use platform threads?**

Yes: `config.withThreadFactory(...)`. But the design assumes tasks that block most of the time, and virtual threads make one thread for each task cheap.

**Can I fork after `join`? Can a different thread call `fork`?**

No. Only the owner thread can call `fork`, `join` and `close`, and the scope is done after `join`. The JDK throws an exception if you break the structure.

**Is this a replacement for `CompletableFuture`?**

For "one task that splits into independent subtasks", yes, and the code is easier to read. For pipelines, streams of events, or tasks that depend on each other, no. The JDK architects say that `StructuredTaskScope` is "the on-ramp" and is for independent tasks only.

**Is this the same as `ForkJoinPool`?**

No. Fork/join is for CPU work that you divide. Structured concurrency is for tasks that block: network calls, database calls.

**What about scoped values?**

A `ScopedValue` that is bound in the parent is visible in all the subtasks of the scope, with no parameter. It is final since JDK 25. It was out of scope today.

## About the model

**The abstract said four cases: offer, sold out, service down, too slow. You have three.**

Service down and too slow are two causes of one business fact. The caller does the same thing in the two cases. If one day the caller needs the difference, we add a record and the compiler finds each place to change.

**Why not `Result<T, E>` or `Either`?**

A generic `Result` says "it worked or it did not". The sealed interface says what happened in the words of the business. For three cases with different data, a specific sum type is easier to read. My article on algebraic data types shows `Result<T, E>` too.

**Why not `Optional<Offer>`?**

`Optional` has two cases and no reason. Sold out and no answer are different facts for the user: one means "do not try again", the other means "try again later".

**Why are the records inside the interface?**

Then the `permits` clause is not necessary, and the full model is on one screen. In a large code base, separate files are also fine.

**Does the pattern matching `switch` cost performance?**

No measurable cost for this use. The compiler makes a type switch with `invokedynamic`. The network call costs a million times more.

## About production

**Can I use a preview API in production?**

You can, with `--enable-preview`, but the class files run only on the same JDK release. I recommend that you wait for JDK 28, or that you isolate the scope code behind one class, as we did with `SearchFlightsService`.

**Does it work with Spring or with an HTTP client?**

The scope does not know about frameworks. Each blocking call that reacts to interruption works. The JDK `HttpClient.send` reacts to interruption. Check your JDBC driver: some drivers do not.

**What about `synchronized` and pinning?**

Since JDK 24 (JEP 491), a virtual thread that blocks inside `synchronized` releases its carrier. Pinning is not a common problem now.

**How do I test this code?**

The port is an interface. In a test, give fake ports with a delay and a behavior, as `Scenarios` does. Assert on the `SearchOutcome` value. No mock of threads is necessary.
