# Add

**Use for:** `+`, "add", "plus", "sum of", "total of", "more than"

**Command:**

```
kotlin calculate.main.kts add <number> <number> [more numbers]
```

Give the numbers in the order they are written.

## Examples

| Request | Command | Prints |
|---|---|---|
| `2 + 3` | `kotlin calculate.main.kts add 2 3` | `5` |
| `add 2, 3 and 4` | `kotlin calculate.main.kts add 2 3 4` | `9` |

## Edge cases

| Request | Command | Prints |
|---|---|---|
| Decimals: `0.1 + 0.2` | `kotlin calculate.main.kts add 0.1 0.2` | `0.3` |
| A negative number: `-5 + 5` | `kotlin calculate.main.kts add -5 5` | `0` |

"And" on its own is not an operation. For `5 and 3`, ask which operation to use.

Next: go back to step 4 in [workflow.md](../workflow.md).
