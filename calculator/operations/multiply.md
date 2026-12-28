# Multiply

**Use for:** `×`, `*`, `x` between numbers, "multiply", "times", "product of", "double" (multiply by 2), "triple" (multiply by 3)

**Command:**

```
kotlin calculate.main.kts multiply <number> <number> [more numbers]
```

Give the numbers in the order they are written.

## Examples

| Request | Command | Prints |
|---|---|---|
| `3 × 4` | `kotlin calculate.main.kts multiply 3 4` | `12` |
| "double 8" | `kotlin calculate.main.kts multiply 8 2` | `16` |

## Edge cases

| Request | Command | Prints |
|---|---|---|
| Two negatives: `-4 × -6` | `kotlin calculate.main.kts multiply -4 -6` | `24` |
| By zero: `-4 × 0` | `kotlin calculate.main.kts multiply -4 0` | `0` |
| Decimals: `2.5 × 4` | `kotlin calculate.main.kts multiply 2.5 4` | `10` |
| Large numbers: `999999 × 999999` | `kotlin calculate.main.kts multiply 999999 999999` | `999998000001` |

Next: go back to step 4 in [workflow.md](../workflow.md).
