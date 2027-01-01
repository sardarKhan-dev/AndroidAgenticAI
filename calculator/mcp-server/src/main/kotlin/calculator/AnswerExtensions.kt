package calculator

import io.modelcontextprotocol.kotlin.sdk.types.CallToolResult
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/** The answer as an MCP result. It holds the same JSON twice: as data for programs and as text for the LLM. */
fun Answer.toToolResult(): CallToolResult {
    val json = toJson()
    return CallToolResult(
        content = listOf(TextContent(json.toString())),
        structuredContent = json,
        isError = this is Answer.Failure,
    )
}

private fun Answer.toJson(): JsonObject = when (this) {
    is Answer.Success -> buildJsonObject {
        put(JsonKey.OK, true)
        put(JsonKey.RESULT, result)
    }

    is Answer.Failure -> buildJsonObject {
        put(JsonKey.OK, false)
        putJsonObject(JsonKey.ERROR) {
            put(JsonKey.CODE, code.name)
            put(JsonKey.MESSAGE, Strings.error(code, detail))
        }
    }
}
