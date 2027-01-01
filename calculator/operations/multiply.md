# Multiply

**Use for:** `×`, `*`, `x` between numbers, "multiply", "times", "product of", "double" (multiply by 2), "triple" (multiply by 3)

**Call `calculate` with:**

```json
{"operation": "multiply", "numbers": ["<number>", "<number>"]}
```

Give the numbers in the order they are written. There can be more than two.

## Examples

| Request | Tool call | Returns |
|---|---|---|
| `3 × 4` | `{"operation": "multiply", "numbers": ["3", "4"]}` | `12` |
| "double 8" | `{"operation": "multiply", "numbers": ["8", "2"]}` | `16` |

## Edge cases

| Request | Tool call | Returns |
|---|---|---|
| Two negatives: `-4 × -6` | `{"operation": "multiply", "numbers": ["-4", "-6"]}` | `24` |
| By zero: `-4 × 0` | `{"operation": "multiply", "numbers": ["-4", "0"]}` | `0` |
| Decimals: `2.5 × 4` | `{"operation": "multiply", "numbers": ["2.5", "4"]}` | `10` |
| Large numbers: `999999 × 999999` | `{"operation": "multiply", "numbers": ["999999", "999999"]}` | `999998000001` |

Next: go back to step 4 in [workflow.md](../workflow.md).
