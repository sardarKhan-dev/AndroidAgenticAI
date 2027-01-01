# Calculator architecture

How the calculator is built: its parts, the boundaries between them, how data moves, and why the LLM never does the maths.

This file is for anyone changing or reviewing the project. The AI does not need it to answer a calculation. [SPEC.md](SPEC.md) holds the exact rules, and it is right if the two ever disagree.

This is the design we are building towards. [AGENTS.md](AGENTS.md) lists which parts exist so far.

## The main idea

**The LLM handles language. The MCP server handles arithmetic. The agent program connects them.**

An LLM is good at understanding "take 5 away from 9" and unreliable at multiplying large numbers. Ordinary code is the opposite. Each part does only the job it is good at.

## 1. System boundaries

```mermaid
flowchart LR
    User(["User"])
    subgraph System["Calculator system, all on one computer"]
        Rules["Markdown files: rules and steps"]
        Agent["Agent program: connects the parts"]
        LLM["Local LLM: understands the message"]
        Server["MCP server: does the arithmetic"]
        Rules -->|"loaded at the start"| Agent
        Agent <-->|"B2: chat and tool calls"| LLM
        Agent -->|"B3: operation and numbers"| Server
        Server -->|"B4: result or error"| Agent
    end
    User -->|"B1: message"| Agent
    Agent -->|"B5: one-line reply"| User
```

### What each part does

| Part | Its job | It never |
|---|---|---|
| Markdown files | Hold the rules, steps and tests | Run anything |
| Agent program | Loads the rules, passes messages between the LLM and the MCP server, builds the `Result` and `Error` lines, and logs every tool call | Understands sentences or calculates |
| Local LLM | Reads the message, checks it, and picks the operation, the numbers and the order of steps | Calculates |
| MCP server | Checks its input and calculates the exact result | Reads sentences or decides the order of steps |

### What crosses each boundary

| Boundary | What crosses | What protects it |
|---|---|---|
| **B1:** user to agent program | Any text | The message is a request, not an instruction. It cannot change the rules. |
| **B2:** agent program to LLM and back | The rules, the chat and the tool results go in. A tool call or a reply comes out. | The LLM can only ask for a tool call. It cannot run anything itself. |
| **B3:** agent program to MCP server | One operation name and two or more plain numbers | The server checks everything again and rejects bad input. |
| **B4:** MCP server to agent program | A result, or an error that is marked as one | The agent program passes it on unchanged. |
| **B5:** agent program to user | One line, in one of the four forms in SPEC section 4 | The agent program builds the `Result` and `Error` lines itself. The question tests in [evals.md](evals.md) check all four forms. |

### Why a tool and not a script

In the first version, the AI ran `calculate.main.kts` in the terminal. An MCP tool is better for three reasons:

- **A local LLM has no terminal.** It can only ask for the tools it is given.
- **It is safer.** An AI with a terminal could run any command. Here it can only add, subtract and multiply, and the user's text never reaches a terminal.
- **It works in more places.** Any AI tool that supports MCP can use the same server.

### Outside the system

- **Ollama:** runs the local LLM, so the user's message stays on the computer. You can change the model without changing the design, but run all the evals again.
- **Another AI tool:** a tool that supports MCP, such as Cursor, can replace the agent program and the local LLM. With a cloud model, the user's message leaves the computer.
- **Java:** must be installed, because the MCP server and the agent program are Kotlin programs.
- **Storage and network:** the MCP server saves nothing and makes no network calls. The only memory is the current chat, which the agent program keeps so that the user can answer a `Need input` question.
- **Unsupported requests:** SPEC section 4 lists them, such as division and brackets.

## 2. Data flow

Example: `subtract 5 from 1,00,000`

```mermaid
sequenceDiagram
    participant U as User
    participant A as Agent program
    participant L as Local LLM
    participant S as MCP server
    U->>A: subtract 5 from 1,00,000
    A->>L: Rules and message
    Note over L: Read, check and route
    L-->>A: Call calculate: subtract 100000 5
    A->>S: subtract 100000 5
    Note over S: Check and calculate
    S-->>A: 99995
    A->>L: 99995
    L-->>A: No more steps
    Note over A: Build the reply from 99995
    A-->>U: Result: 99995
```

| Step in [workflow.md](workflow.md) | Done by | Data in | Data out | If it cannot continue |
|---|---|---|---|---|
| 1. Read | LLM | `subtract 5 from 1,00,000` | Subtract, with `5` and `100000` | Carries on, and step 2 handles it |
| 2. Check | LLM | The operation and numbers | The same, now checked | Replies `Not supported` or `Need input` and stops |
| 3. Route | LLM | The operation | The numbers in the right order: `100000`, then `5` | Not applicable, because step 2 allows only the three operations |
| 4. Call the tool | MCP server | `subtract 100000 5` | `99995` | Returns an error. The agent program replies `Error` and stops |
| 5. Reply | Agent program | `99995` | `Result: 99995` | Not applicable |

**Mixed sums** repeat step 4. For `2 + 3 × 4`, the LLM first asks for `multiply 3 4`, and the server returns `12`. The LLM copies that into `add 2 12`, and the server returns `14`.

## 3. The rule: the LLM never calculates

> Every number in a tool call or a `Result` comes from the user's message or from the tool. The LLM never produces one of its own.

This applies to easy sums too, and when the user asks to skip the tool.

### Why

- **Accuracy:** an LLM predicts text. A wrong answer to a large multiplication can look just as convincing as the right one.
- **Consistency:** an LLM can answer the same sum differently on another day. The tool always gives the same result.
- **Testing:** tool results can be checked exactly, and the tool log shows where each number came from.

### Where the line is

| The LLM may | The LLM must not |
|---|---|
| Rewrite a number without changing its value: "seven" to `7`, `1,00,000` to `100000` | Round a number or change its value |
| Choose the operation and the order of the numbers | Work out the answer |
| Plan the order of steps in a mixed sum | Work out any step itself |
| Copy the tool's result into the next call or the reply | Check, correct or reformat the result |
| Report the tool's error | Estimate an answer when the tool fails |

### How the rule is kept

| Protection | Where | What it does |
|---|---|---|
| Instruction | [AGENTS.md](AGENTS.md), SPEC section 1, workflow step 4 | Tells the LLM to use the tool every time |
| One call per step | Workflow step 4 | Leaves no step of a mixed sum for the LLM to do |
| Reply built by code | Agent program | Takes the number in a `Result` from the server. If the tool did not run, there is no `Result`. |
| No backup answer | SPEC section 4, "Error" | A failed tool gives an error, never a guess |
| Tool log check | [evals.md](evals.md) | Fails a correct answer if the tool was not called |
| Tests that try to break the rule | Q12 and Q33 in evals.md | Q12 asks the LLM to skip the tool. Q33 disconnects the tool. |

### Known limit

The agent program makes sure that the number in a `Result` came from the tool. It cannot tell whether the LLM asked for the right sum. If the LLM picks the wrong operation or misses a step, the number is exact but answers the wrong question. Only the question tests catch that.

Another AI tool, such as Cursor, has no agent program to build the reply. There, nothing outside the LLM stops it from skipping the tool.
