package calculator

import calculator.Answer.Failure
import calculator.Answer.Success

private val numberFormat = Regex(NUMBER_PATTERN)

/** Checks the request in the order that the contract sets, then calculates. The first problem found is the answer. */
fun calculate(operationName: String?, numbers: List<String>): Answer {
    val operation = operationName?.let(Operation::fromId)
    return when {
        operationName == null -> Failure(ErrorCode.NO_OPERATION)
        operation == null -> Failure(ErrorCode.UNSUPPORTED_OPERATION, operationName)
        numbers.size < MIN_NUMBERS -> Failure(ErrorCode.TOO_FEW_NUMBERS)
        else -> numbers.firstNotNullOfOrNull(::findProblem) ?: Success(exactResult(operation, numbers))
    }
}

private fun findProblem(number: String): Failure? = when {
    !numberFormat.matches(number) -> Failure(ErrorCode.NOT_A_NUMBER, number)
    number.count(Char::isDigit) > MAX_DIGITS -> Failure(ErrorCode.TOO_MANY_DIGITS, MAX_DIGITS.toString())
    else -> null
}

private fun exactResult(operation: Operation, numbers: List<String>): String =
    operation.calculate(numbers.map { it.toBigDecimal() }).stripTrailingZeros().toPlainString()
