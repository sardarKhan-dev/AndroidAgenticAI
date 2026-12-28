# Subtract

**Use for:** `-`, "subtract", "minus", "take away", "less than", "difference between"

**Command:**

```
kotlin calculate.main.kts subtract <start number> <number to take away> [more numbers to take away]
```

**Order matters.** Put the number you start with first, even when the request says it last.

| Wording | Start number | Take away |
|---|---|---|
| `9 - 5`, "9 minus 5", "9 take away 5" | 9 | 5 |
| "subtract 5 from 9", "take 5 away from 9", "5 less than 9" | 9 | 5 |
| `subtract 9 5`, with no "from" | 9 | 5 |
| "difference between 5 and 9" (use the order written) | 5 | 9 |

## Examples

| Request | Command | Prints |
|---|---|---|
| `9 - 5` | `kotlin calculate.main.kts subtract 9 5` | `4` |
| "subtract 5 from 9" | `kotlin calculate.main.kts subtract 9 5` | `4` |

## Edge cases

| Request | Command | Prints |
|---|---|---|
| Answer below zero: `5 - 9` | `kotlin calculate.main.kts subtract 5 9` | `-4` |
| Taking away a negative: `5 - -3` | `kotlin calculate.main.kts subtract 5 -3` | `8` |
| Three numbers: `10 - 2 - 3` | `kotlin calculate.main.kts subtract 10 2 3` | `5` |

Next: go back to step 4 in [workflow.md](../workflow.md).
