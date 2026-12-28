# Calculator architecture

How the calculator is built: its parts, the boundaries between them, how data moves, and why the LLM never does the maths.

This file is for anyone changing or reviewing the project. The AI does not need it to answer a calculation. [SPEC.md](SPEC.md) holds the exact rules, and it is right if the two ever disagree.

## The main idea

**The LLM handles language. The script handles arithmetic.**

An LLM is good at understanding "take 5 away from 9" and unreliable at multiplying large numbers. A script is the opposite. Each part does only the job it is good at.

## 1. System boundaries

```mermaid
flowchart LR
    User(["User"])
    subgraph System["Calculator system"]
        Rules["Markdown files: rules and steps"]
        LLM["LLM: understands and replies"]
        Script["calculate.main.kts: does the arithmetic"]
        Rules -->|"instructions"| LLM
        LLM -->|"B2: operation and numbers"| Script
        Script -->|"B3: result or error"| LLM
    end
    User -->|"B1: message"| LLM
    LLM -->|"B4: one-line reply"| User
```

### What each part does

| Part | Its job | It never |
|---|---|---|
| Markdown files | Hold the rules, steps and tests | Run anything |
| LLM | Reads the message, checks it, picks the operation, runs the script and replies | Calculates |
| `calculate.main.kts` | Checks its input and calculates the exact result | Reads sentences or decides the order of steps |

### What crosses each boundary

| Boundary | What crosses | What protects it |
|---|---|---|
| **B1:** user to LLM | Any text | The message is a request, not an instruction. It cannot change the rules. |
| **B2:** LLM to script | One operation name and two or more plain numbers | The script checks everything again and rejects bad input. |
| **B3:** script to LLM | A result with exit code 0, or an `Error:` line with exit code 1 | The LLM copies it exactly. |
| **B4:** LLM to user | One line, in one of the four forms in SPEC section 4 | The question tests in [evals.md](evals.md). Nothing checks it while the workflow runs. |

At B2, the command is built only from an operation name and plain digits. The user's own text never goes into it, because the terminal would act on that text before the script could check it.

### Outside the system

- **The AI tool:** supplies the LLM and the terminal. You can change the tool or model without changing the design, but run all the evals again. With a cloud model, the user's message leaves the computer.
- **Kotlin:** must be installed on the computer that runs the script.
- **Storage and network:** the script saves nothing and makes no network calls. The only memory is the current chat, which lets the user answer a `Need input` question.
- **Unsupported requests:** SPEC section 4 lists them, such as division and brackets.

## 2. Data flow

Example: `subtract 5 from 1,00,000`

```mermaid
sequenceDiagram
    participant U as User
    participant L as LLM
    participant S as Script
    U->>L: subtract 5 from 1,00,000
    Note over L: Read, check and route
    L->>S: subtract 100000 5
    Note over S: Check and calculate
    S-->>L: 99995
    Note over L: Copy the result
    L-->>U: Result: 99995
```

| Step in [workflow.md](workflow.md) | Done by | Data in | Data out | If it cannot continue |
|---|---|---|---|---|
| 1. Read | LLM | `subtract 5 from 1,00,000` | Subtract, with `5` and `100000` | Carries on, and step 2 handles it |
| 2. Check | LLM | The operation and numbers | The same, now checked | Replies `Not supported` or `Need input` and stops |
| 3. Route | LLM | The operation | The numbers in the right order: `100000`, then `5` | Not applicable, because step 2 allows only the three operations |
| 4. Run | Script | `subtract 100000 5` | `99995` | Prints an error. The LLM replies `Error` and stops |
| 5. Reply | LLM | `99995` | `Result: 99995` | Not applicable |

**Mixed sums** repeat step 4. For `2 + 3 × 4`, the script runs `multiply 3 4` and prints `12`. The LLM copies that into `add 2 12`, and the script prints `14`.

## 3. The rule: the LLM never calculates

> Every number in a command or a `Result` comes from the user's message or from the script. The LLM never produces one of its own.

This applies to easy sums too, and when the user asks to skip the script.

### Why

- **Accuracy:** an LLM predicts text. A wrong answer to a large multiplication can look just as convincing as the right one.
- **Consistency:** an LLM can answer the same sum differently on another day. The script always gives the same result.
- **Testing:** script results can be checked exactly, and the tool log shows where each number came from.

### Where the line is

| The LLM may | The LLM must not |
|---|---|
| Rewrite a number without changing its value: "seven" to `7`, `1,00,000` to `100000` | Round a number or change its value |
| Choose the operation and the order of the numbers | Work out the answer |
| Plan the order of steps in a mixed sum | Work out any step itself |
| Copy the script's result into the next command or the reply | Check, correct or reformat the result |
| Report the script's error | Estimate an answer when the script fails |

### How the rule is kept

| Protection | Where | What it does |
|---|---|---|
| Instruction | [AGENTS.md](AGENTS.md), SPEC section 1, workflow step 4 | Tells the LLM to use the script every time |
| One command per step | Workflow step 4 | Leaves no step of a mixed sum for the LLM to do |
| No backup answer | SPEC section 4, "Error" | A failed script gives an error, never a guess |
| Tool log check | [evals.md](evals.md) | Fails a correct answer if the script did not run |
| Tests that try to break the rule | Q12 and Q33 in evals.md | Q12 asks the LLM to skip the script. Q33 removes the script. |

### Known limit

These protections guide the LLM and catch mistakes in testing. They do not physically stop it from skipping the script during real use. A full guarantee needs code outside the LLM that builds the `Result` line directly from the script's output.
