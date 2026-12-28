// Adds, subtracts or multiplies two or more numbers and prints the exact result.
// Usage: kotlin calculate.main.kts <add|subtract|multiply> <number> <number> [more numbers]
// The rules and error messages are defined in SPEC.md, section 5.

import java.math.BigDecimal
import kotlin.system.exitProcess

val maxDigits = 15

// Plain digits only. This also blocks input like 1e999999999, which would use up all the memory.
val numberFormat = Regex("-?[0-9]+(\\.[0-9]+)?")

fun fail(message: String): Nothing {
    System.err.println("Error: $message")
    exitProcess(1)
}

fun parseNumber(text: String): BigDecimal {
    if (!numberFormat.matches(text)) fail("not a number: $text")
    if (text.count { it.isDigit() } > maxDigits) {
        fail("numbers longer than $maxDigits digits are not supported")
    }
    return text.toBigDecimal()
}

val operation = args.firstOrNull() ?: fail("no operation given")
val calculate: (BigDecimal, BigDecimal) -> BigDecimal = when (operation) {
    "add" -> { a, b -> a + b }
    "subtract" -> { a, b -> a - b }
    "multiply" -> { a, b -> a * b }
    else -> fail("unsupported operation: $operation")
}

val values = args.drop(1)
if (values.size < 2) fail("need at least two numbers")

val result = values.map { parseNumber(it) }.reduce(calculate)
println(if (result.signum() == 0) "0" else result.stripTrailingZeros().toPlainString())
