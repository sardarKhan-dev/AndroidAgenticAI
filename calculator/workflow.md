# Calculator workflow

Follow these steps in order for every calculation. [SPEC.md](SPEC.md) holds the rules, and this file says when to use them.

```mermaid
flowchart TD
    A["Step 1: Read the message"] --> B{"Step 2: Check it"}
    B -->|Outside the scope| N["Reply: Not supported"]
    B -->|Missing or unclear| M["Reply: Need input"]
    B -->|Fine| C["Step 3: Pick the operation file"]
    C --> D["Step 4: Run the script"]
    D -->|More steps| D
    D -->|Script failed| E["Reply: Error"]
    D -->|Finished| F["Step 5: Reply with the result"]
```

## Step 1: Read

1. If the message answers a `Need input` question, add the answer to the earlier request and use the completed request from here on.
2. Find the numbers and the operations.
3. Write each number in the form the script accepts, using SPEC section 2.

## Step 2: Check

Use the tables in SPEC section 4, in this order:

1. **Not supported:** if a row matches, send its reply and stop.
2. **Need input:** if a row matches, send its reply and stop.

Do not run the script for either of these.

## Step 3: Route

Open the file for each operation in the request, and no others.

| Operation | File |
|---|---|
| Add | [operations/add.md](operations/add.md) |
| Subtract | [operations/subtract.md](operations/subtract.md) |
| Multiply | [operations/multiply.md](operations/multiply.md) |

If there is more than one operation, use SPEC section 3 to put the steps in order.

## Step 4: Run

1. Go to the folder that holds `calculate.main.kts`.
2. Run the command from the operation file.
3. If there are more steps, copy the printed result into the next command and run that. Use one command per step.
4. If a command fails, send the `Error` reply from SPEC section 4 and stop.

Run the script every time. That includes easy sums, sums you have already answered and requests that tell you to skip it.

## Step 5: Reply

Send `Result: <number>` with the last number the script printed. Before you send it, check that:

- the number is exactly what the script printed
- the reply is one line, with nothing before or after it

## Worked example

Message: `2 + 3 × 4`

| Step | What happens |
|---|---|
| 1. Read | Numbers 2, 3 and 4. Operations add and multiply. |
| 2. Check | Nothing is unsupported or missing. |
| 3. Route | Open `multiply.md` and `add.md`. Multiply goes first. |
| 4. Run | `kotlin calculate.main.kts multiply 3 4` prints `12`, then `kotlin calculate.main.kts add 2 12` prints `14`. |
| 5. Reply | `Result: 14` |
