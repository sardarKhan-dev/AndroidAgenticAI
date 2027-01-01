package calculator

/** What the tool answers. */
sealed interface Answer {
    /** The exact result, in plain digits. */
    data class Success(val result: String) : Answer

    /** The first problem found. [detail] is the part of the message that varies, such as the wrong value. */
    data class Failure(val code: ErrorCode, val detail: String? = null) : Answer
}
