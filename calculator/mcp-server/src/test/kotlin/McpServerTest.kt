package calculator

import java.io.File
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit.SECONDS
import kotlin.concurrent.thread
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.TestInstance

/**
 * Starts the real server and talks to it over stdin and stdout, as an AI tool does.
 * The tests are the tables in evals.md and specs/001-core-operations.md, so each one is written down only once.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class McpServerTest {
    private val evals = File("../evals.md")
    private val contract = File("../specs/001-core-operations.md")
    private val server = ServerProcess()

    @AfterAll
    fun `server stops when its input closes`() = assertTrue(server.stop())

    @Test
    fun `offers one tool, as the contract describes it`() {
        val tool = server.request("tools/list", "{}")["tools"]!!.jsonArray.single().jsonObject
        val schema = contract.readText().substringAfter("### JSON Schema").substringAfter("```json").substringBefore("```")

        assertEquals(rows(contract, "Tool name").single()[1], tool["name"]!!.jsonPrimitive.content)
        assertEquals(rows(contract, "Tool description").single()[1], tool["description"]!!.jsonPrimitive.content)
        assertEquals(json(schema) - "additionalProperties", tool["inputSchema"])
    }

    @TestFactory
    fun `tool tests in evals`() = rows(evals, "T").map { (id, checks, request, expected, ok) ->
        dynamicTest("$id $checks") {
            val answer = server.calculate(fullRequest(request))
            val text = answer["result"] ?: answer["error"]!!.jsonObject["message"]!!
            assertEquals(ok to expected, answer["ok"].toString() to text.jsonPrimitive.content)
        }
    }

    @TestFactory
    fun `results in the contract`() =
        listOf("ADD-" to "add", "SUB-" to "subtract", "MUL-" to "multiply").flatMap { (prefix, operation) ->
            rows(contract, prefix).map { (id, checks, numbers, result) ->
                dynamicTest("$id $checks") {
                    val answer = server.calculate("""{"operation": "$operation", "numbers": $numbers}""")
                    assertEquals(json("""{"ok": true, "result": $result}"""), answer)
                }
            }
        }

    @Test
    fun `MUL-9 too big for Double`() {
        val answer = server.calculate(fullRequest("multiply" + " 999999999999999".repeat(21)))
        val exact = 999999999999999.toBigInteger().pow(21).toString()
        assertEquals(315, exact.length)
        assertEquals(exact, answer["result"]!!.jsonPrimitive.content)
    }

    @TestFactory
    fun `errors in the contract`() = rows(contract, "ERR-")
        .filter { (id) -> id != "ERR-13" }
        .map { (id, checks, request, code, message) ->
            dynamicTest("$id $checks") {
                val expected = json("""{"ok": false, "error": {"code": "$code", "message": "$message"}}""")
                assertEquals(expected, server.calculate(request))
            }
        }

    // This request is not valid JSON, so the MCP library rejects it before it reaches the tool.
    @Test
    fun `ERR-13 gets no result and the server keeps working`() {
        val request = rows(contract, "ERR-13").single()[2]
        assertNull(server.reply("tools/call", """{"name": "calculate", "arguments": $request}""")["result"])
        assertEquals(json("""{"ok": true, "result": "5"}"""), server.calculate(fullRequest("add 2 3")))
    }
}

/** The server in its own process. Every message is one line of JSON. */
private class ServerProcess {
    private val process = ProcessBuilder(
        "${System.getProperty("java.home")}/bin/java",
        "-cp",
        System.getProperty("java.class.path"),
        "calculator.MainKt",
    ).redirectError(ProcessBuilder.Redirect.INHERIT).start()
    private val input = process.outputStream.bufferedWriter()
    private val output = LinkedBlockingQueue<String>()
    private var lastId = 0

    init {
        thread(isDaemon = true) { process.inputStream.bufferedReader().forEachLine(output::put) }
        val client = """{"name": "test", "version": "1"}"""
        request("initialize", """{"protocolVersion": "2025-11-25", "capabilities": {}, "clientInfo": $client}""")
        send("""{"jsonrpc": "2.0", "method": "notifications/initialized"}""")
    }

    fun request(method: String, params: String): JsonObject =
        reply(method, params).let { it["result"]?.jsonObject ?: error("protocol error: $it") }

    fun reply(method: String, params: String): JsonObject {
        val id = ++lastId
        send("""{"jsonrpc": "2.0", "id": $id, "method": "$method", "params": $params}""")
        val line = output.poll(20, SECONDS) ?: error("no answer to $method $params")
        return json(line).also { assertEquals(id, it["id"]!!.jsonPrimitive.int) }
    }

    /** Calls the tool and returns its answer, after checking that the text and the error flag agree with it. */
    fun calculate(arguments: String): JsonObject {
        val result = request("tools/call", """{"name": "calculate", "arguments": $arguments}""")
        val answer = result["structuredContent"]!!.jsonObject
        assertEquals(answer, json(result["content"]!!.jsonArray.single().jsonObject["text"]!!.jsonPrimitive.content))
        assertEquals(!answer["ok"]!!.jsonPrimitive.boolean, result["isError"]?.jsonPrimitive?.boolean ?: false)
        return answer
    }

    /** Closes the input and reports whether the server then stopped by itself. */
    fun stop(): Boolean {
        input.close()
        return process.waitFor(10, SECONDS).also { process.destroyForcibly() }
    }

    private fun send(message: String) {
        input.write(message)
        input.newLine()
        input.flush()
    }
}

private fun json(text: String): JsonObject = Json.parseToJsonElement(text).jsonObject

/** Turns the short form in evals.md, such as `add 2 3`, into the full request. */
private fun fullRequest(text: String): String {
    if (text.startsWith("{")) return text
    val words = text.split(" ")
    return """{"operation": "${words.first()}", "numbers": [${words.drop(1).joinToString { "\"$it\"" }}]}"""
}

/** The table rows in a Markdown file whose first cell starts with [id]. */
private fun rows(file: File, id: String): List<List<String>> = file.readLines()
    .filter { it.startsWith("| $id") }
    .map { row -> row.removeSurrounding("|").split("|").map { it.trim().removeSurrounding("`") } }
    .ifEmpty { error("no $id rows in $file") }
