package calculator

import java.util.ResourceBundle

/** The texts in strings.properties. They follow the computer's language if it has a translation, or else English. */
object Strings {
    private val texts = ResourceBundle.getBundle(STRINGS_BUNDLE)

    val toolDescription: String = texts.getString(TOOL_DESCRIPTION_KEY)

    fun error(code: ErrorCode, detail: String?): String = texts.getString(code.name).format(detail)
}
