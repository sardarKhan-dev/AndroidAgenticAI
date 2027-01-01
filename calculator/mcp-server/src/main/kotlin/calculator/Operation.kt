package calculator

import java.math.BigDecimal

/** The operations that the tool offers. [id] is the name used in a request. */
enum class Operation(val id: String, private val combine: (BigDecimal, BigDecimal) -> BigDecimal) {
    ADD("add", BigDecimal::add),
    SUBTRACT("subtract", BigDecimal::subtract),
    MULTIPLY("multiply", BigDecimal::multiply),
    ;

    /** The exact result, working through the numbers from left to right. */
    fun calculate(numbers: List<BigDecimal>): BigDecimal = numbers.reduce(combine)

    companion object {
        fun fromId(id: String): Operation? = entries.find { it.id == id }
    }
}
