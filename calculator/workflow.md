# Calculator workflow

Follow these steps in order for every calculation. [SPEC.md](SPEC.md) holds the rules, and this file says when to use them.

```mermaid
flowchart TD
    A["Step 1: Read the message"] --> B{"Step 2: Check it"}
    B -->|Outside the scope| N["Reply: Not supported"]
    B -->|Missing or unclear| M["Reply: Need input"]
    B -->|Fine| C["Step 3: Pick the operation file"]
    C --> D["Step 4: Call the tool"]
    D -->|More steps| D
    D -->|Tool failed| E["Reply: Error"]
    D -->|Finished| F["Step 5: Reply with the result"]
```

## Step 1: Read

1. If the message answers a `Need input` question, add the answer to the earlier request and use the completed request from here on.
2. Find the numbers and the operations.
3. Write each number in the form the tool accepts, using SPEC section 2.

## Step 2: Check

Use the tables in SPEC section 4, in this order:

1. **Not supported:** if a row matches, send its reply and stop.
2. **Need input:** if a row matches, send its reply and stop.

Do not call the tool for either of these.

## Step 3: Route

Use the file for each operation in the request, and no others. The agent program has already loaded these files. In another AI tool, open the ones you need.

| Operation | File |
|---|---|
| Add | [operations/add.md](operations/add.md) |
| Subtract | [operations/subtract.md](operations/subtract.md) |
| Multiply | [operations/multiply.md](operations/multiply.md) |

If there is more than one operation, use SPEC section 3 to put the steps in order.

## Step 4: Call the tool

1. Call the `calculate` tool in the form the operation file shows.
2. If there are more steps, wait for the result, then copy it into the next call. Make one call per step.
3. If a call fails, or there is no `calculate` tool, send the `Error` reply from SPEC section 4 and stop.

Call the tool every time. That includes easy sums, sums you have already answered and requests that tell you to skip it. Never use the terminal or code instead.

## Step 5: Reply

Send `Result: <number>` with the `result` from the last call. Before you send it, check that:

- the number is exactly what the tool returned
- the reply is one line, with nothing before or after it

## Worked example

Message: `2 + 3 × 4`

| Step | What happens |
|---|---|
| 1. Read | Numbers 2, 3 and 4. Operations add and multiply. |
| 2. Check | Nothing is unsupported or missing. |
| 3. Route | Use `multiply.md` and `add.md`. Multiply goes first. |
| 4. Call the tool | `{"operation": "multiply", "numbers": ["3", "4"]}` returns `12`, then `{"operation": "add", "numbers": ["2", "12"]}` returns `14`. |
| 5. Reply | `Result: 14` |
