# Add

**Use for:** `+`, "add", "plus", "sum of", "total of", "more than"

**Call `calculate` with:**

```json
{"operation": "add", "numbers": ["<number>", "<number>"]}
```

Give the numbers in the order they are written. There can be more than two.

## Examples

| Request | Tool call | Returns |
|---|---|---|
| `2 + 3` | `{"operation": "add", "numbers": ["2", "3"]}` | `5` |
| `add 2, 3 and 4` | `{"operation": "add", "numbers": ["2", "3", "4"]}` | `9` |

## Edge cases

| Request | Tool call | Returns |
|---|---|---|
| Decimals: `0.1 + 0.2` | `{"operation": "add", "numbers": ["0.1", "0.2"]}` | `0.3` |
| A negative number: `-5 + 5` | `{"operation": "add", "numbers": ["-5", "5"]}` | `0` |

"And" on its own is not an operation. For `5 and 3`, ask which operation to use.

Next: go back to step 4 in [workflow.md](../workflow.md).
