package calculator

// Names and limits from specs/001-core-operations.md. Programs rely on them, so never translate them.
// Text that people read is in strings.properties instead.

const val SERVER_NAME = "calculator"
const val SERVER_VERSION = "1.0.0"
const val TOOL_NAME = "calculate"

const val MIN_NUMBERS = 2
const val MAX_DIGITS = 15

/** Plain digits only. This also blocks input like 1e999999999, which would use up all the memory. */
const val NUMBER_PATTERN = "^-?[0-9]+(\\.[0-9]+)?$"

const val STRINGS_BUNDLE = "calculator.strings"
const val TOOL_DESCRIPTION_KEY = "TOOL_DESCRIPTION"

/** The field names in a request and in an answer. */
object JsonKey {
    const val OPERATION = "operation"
    const val NUMBERS = "numbers"
    const val OK = "ok"
    const val RESULT = "result"
    const val ERROR = "error"
    const val CODE = "code"
    const val MESSAGE = "message"
}

/** The words of the JSON Schema standard that the tool's input schema uses. */
object SchemaKeyword {
    const val DIALECT = "https://json-schema.org/draft/2020-12/schema"
    const val TYPE = "type"
    const val STRING = "string"
    const val ARRAY = "array"
    const val ENUM = "enum"
    const val ITEMS = "items"
    const val MIN_ITEMS = "minItems"
    const val PATTERN = "pattern"
}
