package calculator

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

/** Whether a request has only known fields, each with the right type. A missing field is a different error. */
fun JsonObject.hasValidForm(): Boolean = all { (name, value) ->
    when (name) {
        JsonKey.OPERATION -> value.isText()
        JsonKey.NUMBERS -> value is JsonArray && value.all(JsonElement::isText)
        else -> false
    }
}

/** The operation in a request with a valid form, or null if it is missing. */
val JsonObject.operationName: String?
    get() = get(JsonKey.OPERATION)?.jsonPrimitive?.content

/** The numbers in a request with a valid form, exactly as they were sent. Empty if they are missing. */
val JsonObject.numberTexts: List<String>
    get() = get(JsonKey.NUMBERS)?.jsonArray.orEmpty().map { it.jsonPrimitive.content }

private fun JsonElement.isText(): Boolean = this is JsonPrimitive && isString
