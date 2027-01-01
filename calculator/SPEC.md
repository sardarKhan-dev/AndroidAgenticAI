# Calculator spec

What the calculator accepts, what it refuses and exactly how it replies. If another file disagrees with this one, this one is right.

## 1. Scope

The calculator adds, subtracts and multiplies. Each message holds one calculation with two or more numbers.

The AI reads the request, calls the `calculate` tool and replies. The tool does all the arithmetic. The AI never works out an answer itself.

## 2. Numbers

| Input | Rule | Example |
|---|---|---|
| Whole, decimal or negative number | Accept it | `7`, `0.5`, `-4` |
| Decimal with no leading zero | Add the zero | `.5` becomes `0.5` |
| Leading plus sign | Remove it | `+5` becomes `5` |
| English number words | Change them to digits | "twenty-one" becomes `21`, "minus five" becomes `-5` |
| Thousands commas, in either style | Remove them | `100,000` and `1,00,000` both become `100000` |
| Comma followed by a space | Treat it as a gap between two numbers | `add 2, 3` has the numbers `2` and `3` |
| Any other comma | Ask what it means | `1,5` |

**Length:** each number can have up to 15 digits. Count the digits on both sides of the decimal point, but not the point or the minus sign. The limit also applies to a step result that goes back into the tool.

**Minus signs:** a minus sign belongs to the number in these three places. Anywhere else it means subtract.

- At the start of the sum: `-4 × 6`
- Straight after an operation sign or word: `5 - -3`
- In a list of numbers after an operation word: `multiply 5 -3`

## 3. Order of operations

| Request | Rule | Example |
|---|---|---|
| One operation | Use all the numbers in one go | `10 - 2 - 3` is 5 |
| Mixed operations | Multiply first, then add and subtract from left to right | `2 + 3 × 4` is 14 |
| Steps joined by "then" | Do the steps in the order given | "add 2 and 3, then multiply by 4" is 20 |

## 4. Replies

Every reply is one line of plain text in one of these forms, with nothing before or after it.

| Form | When to use it |
|---|---|
| `Result: <number>` | The tool returned a result. Copy the number exactly, without its quotes. |
| `Not supported: <reason>` | The request is outside the scope. |
| `Need input: <question>` | Something is missing or unclear. |
| `Error: <message>` | The tool failed. |

### Not supported

Check this table before the "Need input" table. Use the first row that matches.

| The request has | Reply |
|---|---|
| Division, fractions or remainders | `Not supported: division` |
| Powers or roots | `Not supported: powers and roots` |
| Percentages | `Not supported: percentages` |
| Brackets, even around one number | `Not supported: brackets` |
| Units, currencies or a word problem | `Not supported: units, currencies and word problems` |
| Number words in another language | `Not supported: number words that are not in English` |
| A number with more than 15 digits | `Not supported: numbers longer than 15 digits` |
| Two or more separate calculations | `Not supported: more than one calculation in a message` |
| Any other maths, or no calculation at all | `Not supported: I only add, subtract and multiply` |

### Need input

Use the first row that matches.

| Problem | Reply |
|---|---|
| A value cannot be read as a number | `Need input: what number do you mean by "<value>"?` |
| There are numbers but no operation | `Need input: which operation: add, subtract or multiply?` |
| There is an operation but no numbers | `Need input: which numbers should I use?` |
| "Subtract 5", with nothing to take it from | `Need input: what number should I subtract 5 from?` |
| Any other operation with only one number | `Need input: what is the second number?` |

### Error

| What happened | Reply |
|---|---|
| The tool returned an error | `Error: <message>`, with the tool's message copied exactly |
| The tool is missing, could not be reached or returned nothing | `Error: the calculator tool did not run` |

## 5. Tool

The MCP server has one tool, `calculate`. One call does one operation.

```json
{ "operation": "subtract", "numbers": ["10", "2", "3"] }
```

- **`operation`:** `add`, `subtract` or `multiply`.
- **`numbers`:** two or more numbers, used from left to right. Put each one in quotes, so that decimals stay exact.

The tool answers in one of two ways:

- **Success:** `{ "ok": true, "result": "5" }`. The result is exact, with no rounding, commas or extra zeros.
- **Failure:** `{ "ok": false, "error": { "code": "TOO_FEW_NUMBERS", "message": "need at least two numbers" } }`

| Problem | Message |
|---|---|
| A request in the wrong form, such as a number without quotes | `invalid request` |
| No operation | `no operation given` |
| Unknown operation | `unsupported operation: <name>` |
| Fewer than two numbers | `need at least two numbers` |
| A value that is not plain digits | `not a number: <value>` |
| A number with more than 15 digits | `numbers longer than 15 digits are not supported` |

The full contract, with the error codes and edge cases, is in [specs/001-core-operations.md](specs/001-core-operations.md).
