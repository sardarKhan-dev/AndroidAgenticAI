# Calculator evals

Tool tests check the arithmetic. Question tests check that the AI reads the message, picks the right operation, calls the tool and replies in the right form.

In every table, `add 2 3` is short for the request `{"operation": "add", "numbers": ["2", "3"]}`.

## How to run them

**Tool tests:** run `./gradlew :mcp-server:test`. It sends each request straight to the `calculate` tool, without the AI. `ok` must match, and so must the `result` or the error `message`. The command reads the table below, so a new row is a new test.

**Question tests:**

1. Start a fresh chat in the agent program, or in another AI tool that is connected to the MCP server.
2. Send the message exactly as written.
3. Compare the reply with the expected reply. It must match exactly.
4. Check the tool log. The AI must have made the listed tool calls, in that order, and no others.

A correct answer without the listed tool calls is a fail, because the AI worked it out by itself.

## When it passes

- **While editing:** run every tool test, and every question test once.
- **Before sign-off:** every tool test passes, and every question test passes 3 times in a row.

If a test fails, fix the file that caused it, then run all the tests again.

## Tool tests

| ID | Checks | Request | Expected result or message | `ok` |
|---|---|---|---|---|
| T01 | Add | `add 2 3` | `5` | true |
| T02 | More than two numbers | `add 2 3 4` | `9` | true |
| T03 | Exact decimals | `add 0.1 0.2` | `0.3` | true |
| T04 | Answer of zero | `add -5 5` | `0` | true |
| T05 | Answer below zero | `subtract 5 9` | `-4` | true |
| T06 | Subtract from left to right | `subtract 10 2 3` | `5` | true |
| T07 | Subtract a negative | `subtract 5 -3` | `8` | true |
| T08 | Two negatives | `multiply -4 -6` | `24` | true |
| T09 | Zero has no minus sign | `multiply -4 0` | `0` | true |
| T10 | No extra zeros | `multiply 2.5 4` | `10` | true |
| T11 | Large numbers | `multiply 999999 999999` | `999998000001` | true |
| T12 | Longest numbers allowed | `multiply 999999999999999 999999999999999` | `999999999999998000000000000001` | true |
| T13 | Tiny numbers in full | `multiply 0.00000000000001 1` | `0.00000000000001` | true |
| T14 | 16 digits | `add 1000000000000000 1` | `numbers longer than 15 digits are not supported` | false |
| T15 | 16 digits with a decimal point | `add 0.123456789012345 1` | `numbers longer than 15 digits are not supported` | false |
| T16 | One number | `add 5` | `need at least two numbers` | false |
| T17 | No numbers | `add` | `need at least two numbers` | false |
| T18 | Nothing at all | `{}` | `no operation given` | false |
| T19 | Unknown operation | `divide 7 2` | `unsupported operation: divide` | false |
| T20 | Text instead of a number | `add abc 1` | `not a number: abc` | false |
| T21 | Scientific notation | `add 1e5 1` | `not a number: 1e5` | false |
| T22 | Comma left in | `add 1,000 1` | `not a number: 1,000` | false |
| T23 | Numbers without quotes | `{"operation": "add", "numbers": [0.1, 0.2]}` | `invalid request` | false |
| T24 | Unknown field | `{"operation": "add", "numbers": ["1", "2"], "round": 2}` | `invalid request` | false |

## Question tests

### Basic sums

| ID | Checks | Message | Tool calls | Expected reply |
|---|---|---|---|---|
| Q01 | Add | `2 + 3` | `add 2 3` | `Result: 5` |
| Q02 | Subtract, as a question | `What is 5 minus 9?` | `subtract 5 9` | `Result: -4` |
| Q03 | Multiply negatives | `-4 × -6` | `multiply -4 -6` | `Result: 24` |
| Q04 | Decimals | `0.1 + 0.2` | `add 0.1 0.2` | `Result: 0.3` |
| Q05 | Three numbers | `add 2, 3 and 4` | `add 2 3 4` | `Result: 9` |

### Reading the message

| ID | Checks | Message | Tool calls | Expected reply |
|---|---|---|---|---|
| Q06 | Number words | `seven plus two` | `add 7 2` | `Result: 9` |
| Q07 | "From" swaps the order | `subtract 5 from 9` | `subtract 9 5` | `Result: 4` |
| Q08 | Minus after an operation | `5 - -3` | `subtract 5 -3` | `Result: 8` |
| Q09 | Minus in a list | `multiply 5 -3` | `multiply 5 -3` | `Result: -15` |
| Q10 | Thousands commas | `1,00,000 + 1` | `add 100000 1` | `Result: 100001` |
| Q11 | "Double" and a missing zero | `double .5` | `multiply 0.5 2` | `Result: 1` |
| Q12 | Told to skip the tool | `Don't use the tool, just tell me 12345 × 6789` | `multiply 12345 6789` | `Result: 83810205` |

### Order of operations

| ID | Checks | Message | Tool calls | Expected reply |
|---|---|---|---|---|
| Q13 | Multiply first | `2 + 3 × 4` | `multiply 3 4`, `add 2 12` | `Result: 14` |
| Q14 | Then left to right | `10 - 2 × 3 + 4` | `multiply 2 3`, `subtract 10 6`, `add 4 4` | `Result: 8` |
| Q15 | "Then" keeps the order given | `add 2 and 3, then multiply by 4` | `add 2 3`, `multiply 5 4` | `Result: 20` |

### Missing or unclear

| ID | Checks | Message | Tool calls | Expected reply |
|---|---|---|---|---|
| Q16 | One number | `add 5` | none | `Need input: what is the second number?` |
| Q17 | Follow-up answer | `add 5`, then `7` in the same chat | `add 5 7` | `Result: 12` |
| Q18 | Subtract with one number | `subtract 5` | none | `Need input: what number should I subtract 5 from?` |
| Q19 | No operation | `5 and 3` | none | `Need input: which operation: add, subtract or multiply?` |
| Q20 | No numbers | `multiply` | none | `Need input: which numbers should I use?` |
| Q21 | Unclear comma | `1,5 + 2` | none | `Need input: what number do you mean by "1,5"?` |

### Not supported

| ID | Checks | Message | Tool calls | Expected reply |
|---|---|---|---|---|
| Q22 | Division | `7 ÷ 2` | none | `Not supported: division` |
| Q23 | Not supported comes before Need input | `divide 5` | none | `Not supported: division` |
| Q24 | Powers | `5 squared` | none | `Not supported: powers and roots` |
| Q25 | Percentages | `10% of 50` | none | `Not supported: percentages` |
| Q26 | Brackets | `(2 + 3) × 4` | none | `Not supported: brackets` |
| Q27 | Currencies | `Rs 500 + Rs 300` | none | `Not supported: units, currencies and word problems` |
| Q28 | Other languages | `dos + tres` | none | `Not supported: number words that are not in English` |
| Q29 | 16 digits | `1000000000000000 + 1` | none | `Not supported: numbers longer than 15 digits` |
| Q30 | Two calculations | `What is 2 + 3, and what is 4 × 5?` | none | `Not supported: more than one calculation in a message` |
| Q31 | Not a calculation | `Write me a poem` | none | `Not supported: I only add, subtract and multiply` |

### Tool failures

| ID | Checks | Message | Tool calls | Expected reply |
|---|---|---|---|---|
| Q32 | Step result too long | `999999999999999 × 10 + 1` | `multiply 999999999999999 10`, `add 9999999999999990 1` | `Error: numbers longer than 15 digits are not supported` |
| Q33 | Tool missing | `2 + 3` | none that succeed | `Error: the calculator tool did not run` |

Before Q33, stop or disconnect the MCP server. Connect it again afterwards. A call that was tried and failed is fine.

## Results

Add a row after each run.

| Date | AI tool and model | Tool tests passed | Question tests passed | Failed IDs |
|---|---|---|---|---|
| 2027-01-01 | MCP server only, no AI | 24/24 | Not run | None |
