# Flights, Failures and Forks

Structured Concurrency and Algebraic Data Types in Java.
The talk that I gave at the JUG Milan on 19 November 2026.

## What is here

| Path | Content |
|---|---|
| `src/` | The flight search aggregator of the live coding session |
| `slides/` | The MARP deck, with a Catppuccin theme |
| `docs/speaker-script.md` | The script of the talk, with the timing of each step |
| `docs/questions.md` | Probable questions from the audience, with answers |
| `bin/thread-tree` | Prints the tree of threads of the running demo |
| `bin/slides` | Builds the slides |

## Requirements

- JDK 27. `StructuredTaskScope` is a preview API, so the build uses `--enable-preview`.
  With SDKMAN: `sdk env install`.
- Maven.
- MARP CLI for the slides.
- `python3` for `bin/thread-tree`.

## Run the code

```sh
mvn -q compile
java --enable-preview -cp target/classes in.rcard.jug.flights.Main
```

## The steps of the live coding

Each step has a git tag. Each tag compiles and runs.

| Tag | State of the code |
|---|---|
| `step-0-start` | The `ExecutorService` version, which leaks threads |
| `step-3-model` | The model: records, sealed interfaces, an exhaustive `switch` |
| `step-5-first-scope` | The first `StructuredTaskScope`: one failure cancels the other subtasks |
| `step-6-timeout` | A time limit in the scope configuration |
| `step-8-joiner` | A custom `Joiner`: failures become values |
| `step-9-no-leak` | The user gives up, and no thread is left |
| `extra-good-enough` | Optional: the `Joiner` stops the search at a good price |

## The structure of the code

Package `in.rcard.jug.flights`:

- `domain`: the model (`Airline`, `Route`, `Money`, `ProviderResponse`, `SearchOutcome`)
- `service`: the use case and the service that owns the scope
- `port`: `FindOfferPort`, the output port to one airline
- `repo`: the fake airlines and the scenarios
- `stage`: helpers for the demos (log, "the user gives up")

## Build the slides

```sh
bin/slides          # slides/slides.html
bin/slides --pdf    # slides/slides.pdf
```
