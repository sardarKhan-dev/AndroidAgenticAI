# 001: Core operations

The exact contract for `add`, `subtract` and `multiply`: what goes in, what comes out, how edge cases behave and how to prove it works.

| | |
|---|---|
| **Covers** | The boundary between the agent program and the arithmetic (B3 and B4 in [architecture.md](../architecture.md)) |
| **Does not cover** | Reading the user's message or wording the reply. Those are in [SPEC.md](../SPEC.md), which is right if the two files disagree. |
| **Status** | Built. The server in [mcp-server/](../mcp-server/) follows this contract, and `./gradlew :mcp-server:test` runs every check in section 4. |

## 1. Request

```json
{ "operation": "subtract", "numbers": ["10", "2", "3"] }
```

| Field | Type | Rule |
|---|---|---|
| `operation` | string | Exactly `add`, `subtract` or `multiply`, in lower case |
| `numbers` | array of strings | Two or more numbers, used from left to right |

Each number is an optional minus sign, then digits, then an optional decimal point with more digits. It can have up to 15 digits, counted on both sides of the point.

**Numbers are strings on purpose.** Many JSON parsers turn a number like `0.1` into a floating-point value, which is already slightly wrong before any calculation starts. A string keeps the exact digits.

### JSON Schema

```json
{
  "$schema": "https://json-schema.org/draft/2020-12/schema",
  "type": "object",
  "properties": {
    "operation": { "type": "string", "enum": ["add", "subtract", "multiply"] },
    "numbers": {
      "type": "array",
      "minItems": 2,
      "items": { "type": "string", "pattern": "^-?[0-9]+(\\.[0-9]+)?$" }
    }
  },
  "required": ["operation", "numbers"],
  "additionalProperties": false
}
```

The schema does not check the 15-digit limit, so the code must.

## 2. Response

**Success:**

```json
{ "ok": true, "result": "5" }
```

`result` is a string holding the exact answer. It has no rounding, commas, exponent or extra zeros, and zero is always `"0"`. It can be longer than 15 digits.

**Failure:**

```json
{ "ok": false, "error": { "code": "NOT_A_NUMBER", "message": "not a number: NaN" } }
```

A response has either `result` or `error`, never both.

### Error codes

Check in this order and return only the first error found.

| Order | Code | When | Message |
|---|---|---|---|
| 1 | `INVALID_REQUEST` | The request is not valid JSON, has an unknown field or has a value of the wrong type | `invalid request` |
| 2 | `NO_OPERATION` | `operation` is missing | `no operation given` |
| 3 | `UNSUPPORTED_OPERATION` | `operation` is not one of the three | `unsupported operation: <name>` |
| 4 | `TOO_FEW_NUMBERS` | `numbers` is missing or has fewer than two values | `need at least two numbers` |
| 5 | `NOT_A_NUMBER` | A value does not match the number format | `not a number: <value>` |
| 5 | `TOO_MANY_DIGITS` | A number has more than 15 digits | `numbers longer than 15 digits are not supported` |

The last two are checked together, one number at a time from left to right.

Our own code makes these checks, not the MCP library, so the codes always match this table. The messages are in [strings.properties](../mcp-server/src/main/resources/calculator/strings.properties), where they can be translated. The codes never change with the language.

### MCP form

This is how the MCP server carries the contract.

| Contract | MCP |
|---|---|
| Tool name | `calculate` |
| Tool description | `Adds, subtracts or multiplies two or more numbers and returns the exact result. Send each number as a string.` |
| Tool hints | Read-only, with no access to anything outside the server |
| JSON Schema in section 1 | The tool's `inputSchema`, without `additionalProperties`. The MCP library cannot publish that line, so the server rejects unknown fields itself. |
| Request | The `arguments` of a `tools/call` request |
| Response | `structuredContent`, with the same JSON as text in `content` |
| `"ok": true` | `isError` is `false` or left out |
| `"ok": false` | `isError` is `true` |

Send every error in the table above as a tool result like this. Do not send it as an MCP protocol error, which the LLM may never see.

### Command-line form

This is how the old script carries the same contract. Remove this section together with `calculate.main.kts`.

| JSON | Command line |
|---|---|
| Request | `kotlin calculate.main.kts <operation> <number> <number> [more numbers]` |
| `"ok": true` | Prints `result` without quotes, exit code 0 |
| `"ok": false` | Prints `Error: ` followed by `message`, exit code 1 |
| `INVALID_REQUEST` | Does not apply, because there is no JSON to read |

## 3. Edge cases

### NaN and Infinity

- **As input:** `"NaN"`, `"Infinity"` and `"-Infinity"` are rejected with `NOT_A_NUMBER`, in any spelling. Without quotes they are not valid JSON, so they give `INVALID_REQUEST`. Some JSON parsers accept them anyway, so turn that option off.
- **As output:** they can never appear. `BigDecimal` has no NaN or Infinity, so a very large answer is written out in full.

### Floating-point precision

All arithmetic uses `BigDecimal`, never `Double` or `Float`.

| Sum | With `Double` | This contract |
|---|---|---|
| 0.1 + 0.2 | 0.30000000000000004 | 0.3 |
| 0.3 - 0.1 | 0.19999999999999998 | 0.2 |
| 1.1 × 1.1 | 1.2100000000000002 | 1.21 |

Create each value from its text: `BigDecimal("0.1")`, not `BigDecimal(0.1)`. The second one copies the floating-point error. Do not set a precision or a rounding mode.

### Other inputs

| Value | Outcome |
|---|---|
| `"-0"` | Accepted as zero. The result is never `"-0"`. |
| `"007"`, `"2.50"` | Accepted as 7 and 2.5. The extra zeros count towards the 15 digits. |
| `"1e5"`, `"0x10"` | `NOT_A_NUMBER` |
| `"1,000"`, `"+5"`, `".5"`, `"5."` | `NOT_A_NUMBER`. The LLM must rewrite these first, using SPEC section 2. |
| Empty text, or any space | `NOT_A_NUMBER` |

## 4. Acceptance criteria

Every row must match exactly.

### Add

| ID | Checks | `numbers` | `result` |
|---|---|---|---|
| ADD-1 | Two numbers | `["2", "3"]` | `"5"` |
| ADD-2 | More than two numbers | `["2", "3", "4"]` | `"9"` |
| ADD-3 | Exact decimals | `["0.1", "0.2"]` | `"0.3"` |
| ADD-4 | Opposite numbers | `["-5", "5"]` | `"0"` |
| ADD-5 | Negative zero | `["-0", "0"]` | `"0"` |
| ADD-6 | Extra zeros | `["007", "2.50"]` | `"9.5"` |
| ADD-7 | Result longer than 15 digits | `["999999999999999", "1"]` | `"1000000000000000"` |

### Subtract

| ID | Checks | `numbers` | `result` |
|---|---|---|---|
| SUB-1 | Two numbers | `["9", "5"]` | `"4"` |
| SUB-2 | Order matters | `["5", "9"]` | `"-4"` |
| SUB-3 | Left to right | `["10", "2", "3"]` | `"5"` |
| SUB-4 | Taking away a negative | `["5", "-3"]` | `"8"` |
| SUB-5 | Exact decimals | `["0.3", "0.1"]` | `"0.2"` |
| SUB-6 | Equal numbers | `["2.5", "2.50"]` | `"0"` |

### Multiply

| ID | Checks | `numbers` | `result` |
|---|---|---|---|
| MUL-1 | Two numbers | `["3", "4"]` | `"12"` |
| MUL-2 | More than two numbers | `["2", "3", "4"]` | `"24"` |
| MUL-3 | Two negatives | `["-4", "-6"]` | `"24"` |
| MUL-4 | Zero has no minus sign | `["-4", "0"]` | `"0"` |
| MUL-5 | Exact decimals | `["1.1", "1.1"]` | `"1.21"` |
| MUL-6 | No extra zeros | `["2.5", "4"]` | `"10"` |
| MUL-7 | Tiny number, no exponent | `["0.00000000000001", "1"]` | `"0.00000000000001"` |
| MUL-8 | Longest numbers allowed | `["999999999999999", "999999999999999"]` | `"999999999999998000000000000001"` |

**MUL-9, too big for `Double`:** multiply 21 copies of `"999999999999999"`. The result is the exact 315-digit number, where `Double` would give Infinity.

### Errors

| ID | Checks | Request | Code | Message |
|---|---|---|---|---|
| ERR-1 | NaN | `{"operation": "add", "numbers": ["NaN", "1"]}` | `NOT_A_NUMBER` | `not a number: NaN` |
| ERR-2 | Infinity | `{"operation": "multiply", "numbers": ["Infinity", "0"]}` | `NOT_A_NUMBER` | `not a number: Infinity` |
| ERR-3 | Negative Infinity | `{"operation": "subtract", "numbers": ["1", "-Infinity"]}` | `NOT_A_NUMBER` | `not a number: -Infinity` |
| ERR-4 | Exponent | `{"operation": "add", "numbers": ["1e5", "1"]}` | `NOT_A_NUMBER` | `not a number: 1e5` |
| ERR-5 | 16 digits | `{"operation": "add", "numbers": ["1000000000000000", "1"]}` | `TOO_MANY_DIGITS` | `numbers longer than 15 digits are not supported` |
| ERR-6 | First bad number wins | `{"operation": "add", "numbers": ["1000000000000000", "abc"]}` | `TOO_MANY_DIGITS` | `numbers longer than 15 digits are not supported` |
| ERR-7 | One number | `{"operation": "add", "numbers": ["5"]}` | `TOO_FEW_NUMBERS` | `need at least two numbers` |
| ERR-8 | Count is checked before format | `{"operation": "add", "numbers": ["abc"]}` | `TOO_FEW_NUMBERS` | `need at least two numbers` |
| ERR-9 | Operation is checked before count | `{"operation": "divide", "numbers": ["7"]}` | `UNSUPPORTED_OPERATION` | `unsupported operation: divide` |
| ERR-10 | Upper case | `{"operation": "ADD", "numbers": ["1", "2"]}` | `UNSUPPORTED_OPERATION` | `unsupported operation: ADD` |
| ERR-11 | No operation | `{}` | `NO_OPERATION` | `no operation given` |

These three can only be tested on the MCP server, because the command line has no JSON:

| ID | Checks | Request | Code | Message |
|---|---|---|---|---|
| ERR-12 | Number not in quotes | `{"operation": "add", "numbers": [0.1, 0.2]}` | `INVALID_REQUEST` | `invalid request` |
| ERR-13 | NaN not in quotes | `{"operation": "add", "numbers": [NaN, "1"]}` | `INVALID_REQUEST` | `invalid request` |
| ERR-14 | Unknown field | `{"operation": "add", "numbers": ["1", "2"], "round": 2}` | `INVALID_REQUEST` | `invalid request` |

ERR-13 is not valid JSON, so the MCP library may reject it before it reaches the tool. That also passes, as long as no result comes back.

### Done when

- Every row above gives exactly the expected response.
- Sending the same request again always gives the same response.
- The code has no `Double` or `Float`.
