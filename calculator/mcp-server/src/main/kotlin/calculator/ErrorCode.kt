package calculator

/** The error codes in the contract. The message for each code is in strings.properties, under the same name. */
enum class ErrorCode {
    INVALID_REQUEST,
    NO_OPERATION,
    UNSUPPORTED_OPERATION,
    TOO_FEW_NUMBERS,
    NOT_A_NUMBER,
    TOO_MANY_DIGITS,
}
