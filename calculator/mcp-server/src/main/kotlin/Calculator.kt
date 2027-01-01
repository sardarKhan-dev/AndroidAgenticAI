package calculator

import java.math.BigDecimal
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

// The arithmetic. The contract is specs/001-core-operations.md, which also sets the order of the checks.

sealed interface Answer {
    data class Success(val result: String) : Answer
    data class Failure(val code: String, val message: String) : Answer
}

private const val MAX_DIGITS = 15

// Plain digits only. This also blocks input like 1e999999999, which would use up all the memory.
private val numberFormat = Regex("-?[0-9]+(\\.[0-9]+)?")

fun calculate(request: JsonObject): Answer {
    if (!hasValidForm(request)) return Answer.Failure("INVALID_REQUEST", "invalid request")

    val operation = request["operation"]?.jsonPrimitive?.content
        ?: return Answer.Failure("NO_OPERATION", "no operation given")
    val apply: (BigDecimal, BigDecimal) -> BigDecimal = when (operation) {
        "add" -> { a, b -> a + b }
        "subtract" -> { a, b -> a - b }
        "multiply" -> { a, b -> a * b }
        else -> return Answer.Failure("UNSUPPORTED_OPERATION", "unsupported operation: $operation")
    }

    val numbers = (request["numbers"] as JsonArray?).orEmpty().map { it.jsonPrimitive.content }
    if (numbers.size < 2) return Answer.Failure("TOO_FEW_NUMBERS", "need at least two numbers")

    val values = numbers.map { text ->
        if (!numberFormat.matches(text)) return Answer.Failure("NOT_A_NUMBER", "not a number: $text")
        if (text.count { it.isDigit() } > MAX_DIGITS) {
            return Answer.Failure("TOO_MANY_DIGITS", "numbers longer than $MAX_DIGITS digits are not supported")
        }
        text.toBigDecimal()
    }

    val result = values.reduce(apply)
    return Answer.Success(if (result.signum() == 0) "0" else result.stripTrailingZeros().toPlainString())
}

// Only known fields, each with the right type. A missing field gets its own error afterwards.
private fun hasValidForm(request: JsonObject): Boolean = request.all { (name, value) ->
    when (name) {
        "operation" -> value.isText()
        "numbers" -> value is JsonArray && value.all { it.isText() }
        else -> false
    }
}

private fun JsonElement.isText(): Boolean = this is JsonPrimitive && isString
