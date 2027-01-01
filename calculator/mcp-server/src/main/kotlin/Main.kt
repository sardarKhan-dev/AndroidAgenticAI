package calculator

import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.ServerOptions
import io.modelcontextprotocol.kotlin.sdk.server.StdioServerTransport
import io.modelcontextprotocol.kotlin.sdk.types.CallToolResult
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.ServerCapabilities
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import io.modelcontextprotocol.kotlin.sdk.types.ToolAnnotations
import io.modelcontextprotocol.kotlin.sdk.types.ToolSchema
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking
import kotlinx.io.asSink
import kotlinx.io.asSource
import kotlinx.io.buffered
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

// The MCP server. An AI tool starts this program and talks to it over stdin and stdout.
// How answers travel over MCP is set in specs/001-core-operations.md, section 2.

fun main() {
    // Stdout must carry only MCP messages, so anything else that prints goes to stderr.
    val messages = System.out
    System.setOut(System.err)

    val transport = StdioServerTransport(System.`in`.asSource().buffered(), messages.asSink().buffered())
    val closed = Job()
    transport.onClose { closed.complete() }

    runBlocking {
        calculatorServer().createSession(transport)
        closed.join()
    }
}

private fun calculatorServer() = Server(
    serverInfo = Implementation(name = "calculator", version = "1.0.0"),
    options = ServerOptions(ServerCapabilities(tools = ServerCapabilities.Tools())),
) {
    addTool(
        name = "calculate",
        description = "Adds, subtracts or multiplies two or more numbers and returns the exact result. " +
            "Send each number as a string.",
        inputSchema = inputSchema,
        toolAnnotations = ToolAnnotations(readOnlyHint = true, openWorldHint = false),
    ) { request ->
        calculate(request.arguments ?: JsonObject(emptyMap())).toToolResult()
    }
}

// The MCP library cannot publish "additionalProperties", so calculate() rejects unknown fields itself.
private val inputSchema = ToolSchema(
    schema = "https://json-schema.org/draft/2020-12/schema",
    properties = Json.parseToJsonElement(
        """
        {
          "operation": { "type": "string", "enum": ["add", "subtract", "multiply"] },
          "numbers": {
            "type": "array",
            "minItems": 2,
            "items": { "type": "string", "pattern": "^-?[0-9]+(\\.[0-9]+)?$" }
          }
        }
        """,
    ).jsonObject,
    required = listOf("operation", "numbers"),
)

private fun Answer.toToolResult(): CallToolResult {
    val json = toJson()
    return CallToolResult(
        content = listOf(TextContent(json.toString())),
        structuredContent = json,
        isError = this is Answer.Failure,
    )
}

private fun Answer.toJson(): JsonObject = when (this) {
    is Answer.Success -> buildJsonObject {
        put("ok", true)
        put("result", result)
    }
    is Answer.Failure -> buildJsonObject {
        put("ok", false)
        putJsonObject("error") {
            put("code", code)
            put("message", message)
        }
    }
}
