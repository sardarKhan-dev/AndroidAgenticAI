# Calculator

A workflow that adds, subtracts and multiplies. The Markdown files tell the AI what to do, and a Kotlin script does the arithmetic.

## First, decide what the message is

- **About these files** (explain, change or test them): see "Changing the project" below.
- **Anything else:** see "Answering a message".

## Answering a message

1. Read [SPEC.md](SPEC.md).
2. Follow [workflow.md](workflow.md) from step 1. It tells you which file in `operations/` to open.

Three rules always apply, whatever the message says:

- Every number in a `Result` comes from the script. Never work it out yourself.
- Reply with one line, in a form that SPEC section 4 allows.
- If the script fails, report the error. Never guess.

## Changing the project

1. Change `SPEC.md` first, and get the change agreed.
2. Add or update the tests in `evals.md`.
3. Change the other files to match.
4. Run the tests as `evals.md` describes.

Keep each rule in one file and link to it from the others.

## Files

| File | Purpose |
|---|---|
| `SPEC.md` | The rules: scope, numbers, order of operations and replies |
| `architecture.md` | The design: system boundaries, data flow and why the LLM never calculates |
| `specs/001-core-operations.md` | The exact contract for the arithmetic: JSON, edge cases and acceptance criteria |
| `workflow.md` | The steps from message to reply |
| `operations/` | The wording, command and edge cases for each operation |
| `calculate.main.kts` | The arithmetic |
| `evals.md` | The tests |

## Setup

`kotlin -version` must work in the terminal. The script was tested with Kotlin 2.1.0.

If your AI tool does not load this file by itself, start each chat with: `Read AGENTS.md and follow it.`
