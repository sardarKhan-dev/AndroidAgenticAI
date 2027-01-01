package calculator

import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.ServerOptions
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.ServerCapabilities
import io.modelcontextprotocol.kotlin.sdk.types.ToolAnnotations
import io.modelcontextprotocol.kotlin.sdk.types.ToolSchema
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/** Creates the MCP server with its one tool, as specs/001-core-operations.md describes it. */
fun createCalculatorServer(): Server = Server(
    serverInfo = Implementation(name = SERVER_NAME, version = SERVER_VERSION),
    options = ServerOptions(ServerCapabilities(tools = ServerCapabilities.Tools())),
) {
    addTool(
        name = TOOL_NAME,
        description = Strings.toolDescription,
        inputSchema = inputSchema,
        toolAnnotations = ToolAnnotations(readOnlyHint = true, openWorldHint = false),
    ) { request ->
        answer(request.arguments ?: JsonObject(emptyMap())).toToolResult()
    }
}

// The MCP library cannot publish "additionalProperties", so hasValidForm() rejects unknown fields instead.
private val inputSchema = ToolSchema(
    schema = SchemaKeyword.DIALECT,
    properties = buildJsonObject {
        putJsonObject(JsonKey.OPERATION) {
            put(SchemaKeyword.TYPE, SchemaKeyword.STRING)
            putJsonArray(SchemaKeyword.ENUM) { Operation.entries.forEach { add(it.id) } }
        }
        putJsonObject(JsonKey.NUMBERS) {
            put(SchemaKeyword.TYPE, SchemaKeyword.ARRAY)
            put(SchemaKeyword.MIN_ITEMS, MIN_NUMBERS)
            putJsonObject(SchemaKeyword.ITEMS) {
                put(SchemaKeyword.TYPE, SchemaKeyword.STRING)
                put(SchemaKeyword.PATTERN, NUMBER_PATTERN)
            }
        }
    },
    required = listOf(JsonKey.OPERATION, JsonKey.NUMBERS),
)

private fun answer(arguments: JsonObject): Answer = if (arguments.hasValidForm()) {
    calculate(arguments.operationName, arguments.numberTexts)
} else {
    Answer.Failure(ErrorCode.INVALID_REQUEST)
}
