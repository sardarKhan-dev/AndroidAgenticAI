# Calculator

A calculator that adds, subtracts and multiplies. The Markdown files tell the AI what to do, and the `calculate` tool on an MCP server does the arithmetic.

## First, decide what the message is

- **About these files** (explain, change or test them): see "Changing the project" below.
- **Anything else:** see "Answering a message".

## Answering a message

1. Read [SPEC.md](SPEC.md).
2. Follow [workflow.md](workflow.md) from step 1. It tells you which file in `operations/` to use.

Three rules always apply, whatever the message says:

- Every number in a `Result` comes from the `calculate` tool. Never work it out yourself, in the terminal or with code.
- Reply with one line, in a form that SPEC section 4 allows.
- If the tool fails, report the error. Never guess.

## Changing the project

1. Change `SPEC.md` first, and get the change agreed.
2. Add or update the tests in `evals.md`.
3. Change the other files to match.
4. Run the tests as `evals.md` describes.

Keep each rule in one file and link to it from the others.

## Files

| File | Purpose |
|---|---|
| `SPEC.md` | The rules: scope, numbers, order of operations, replies and the tool |
| `architecture.md` | The design: system boundaries, data flow and why the LLM never calculates |
| `specs/001-core-operations.md` | The exact contract for the tool: JSON, MCP, edge cases and acceptance criteria |
| `workflow.md` | The steps from message to reply |
| `operations/` | The wording, tool call and edge cases for each operation |
| `evals.md` | The tests |
| `mcp-server/` | The MCP server with the `calculate` tool, and the code that runs the tool tests |
| `build.gradle.kts`, `settings.gradle.kts` | The build files |
| `calculate.main.kts` | The old script, now replaced by the MCP server. Never use it to answer a message. |

## Setup

The calculator needs three parts:

| Part | What it is | Status |
|---|---|---|
| MCP server | A Kotlin program that offers the `calculate` tool | Built |
| Local LLM | Ollama, with a model that can call tools | Not set up yet |
| Agent program | A Kotlin program that loads these files, talks to the LLM and calls the tool | Not built yet |

While the `calculate` tool is not connected, the correct reply to any supported calculation is `Error: the calculator tool did not run`.

### Build the MCP server

You need Java 17 or newer. On a Mac with Android Studio, you can use the Java inside it:

```
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
```

The Gradle wrapper is not in git. After you clone the project, [install Gradle](https://gradle.org/install/) and create the wrapper once, in this folder:

```
gradle wrapper
```

Then build the server:

```
./gradlew :mcp-server:installDist
```

You do not start the server yourself. The agent program or AI tool starts it when it needs it.

### Use it from another AI tool

Another AI tool that supports MCP, such as Cursor, can replace the local LLM and the agent program. For Cursor, put this in `.cursor/mcp.json`, with the full path to this folder:

```json
{
  "mcpServers": {
    "calculator": {
      "command": "/full/path/to/calculator/mcp-server/build/install/mcp-server/bin/mcp-server",
      "env": { "JAVA_HOME": "/Applications/Android Studio.app/Contents/jbr/Contents/Home" }
    }
  }
}
```

If the tool does not load this file by itself, start each chat with: `Read AGENTS.md and follow it.`
