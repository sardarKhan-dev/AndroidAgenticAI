package calculator

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.Assertions.assertEquals
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit.SECONDS
import kotlin.concurrent.thread

/** The server in its own process. Every message is one line of JSON. */
class ServerProcess {
    private val process = ProcessBuilder(
        "${System.getProperty("java.home")}/bin/java",
        "-Duser.language=en", // The tables in the docs are in English.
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
