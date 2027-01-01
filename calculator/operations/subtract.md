# Subtract

**Use for:** `-`, "subtract", "minus", "take away", "less than", "difference between"

**Call `calculate` with:**

```json
{"operation": "subtract", "numbers": ["<start number>", "<number to take away>"]}
```

There can be more than one number to take away.

**Order matters.** Put the number you start with first, even when the request says it last.

| Wording | Start number | Take away |
|---|---|---|
| `9 - 5`, "9 minus 5", "9 take away 5" | 9 | 5 |
| "subtract 5 from 9", "take 5 away from 9", "5 less than 9" | 9 | 5 |
| `subtract 9 5`, with no "from" | 9 | 5 |
| "difference between 5 and 9" (use the order written) | 5 | 9 |

## Examples

| Request | Tool call | Returns |
|---|---|---|
| `9 - 5` | `{"operation": "subtract", "numbers": ["9", "5"]}` | `4` |
| "subtract 5 from 9" | `{"operation": "subtract", "numbers": ["9", "5"]}` | `4` |

## Edge cases

| Request | Tool call | Returns |
|---|---|---|
| Answer below zero: `5 - 9` | `{"operation": "subtract", "numbers": ["5", "9"]}` | `-4` |
| Taking away a negative: `5 - -3` | `{"operation": "subtract", "numbers": ["5", "-3"]}` | `8` |
| Three numbers: `10 - 2 - 3` | `{"operation": "subtract", "numbers": ["10", "2", "3"]}` | `5` |

Next: go back to step 4 in [workflow.md](../workflow.md).
