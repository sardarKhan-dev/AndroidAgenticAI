package calculator

import io.modelcontextprotocol.kotlin.sdk.server.StdioServerTransport
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking
import kotlinx.io.asSink
import kotlinx.io.asSource
import kotlinx.io.buffered

/** Runs the MCP server. An AI tool starts this program and talks to it over stdin and stdout. */
fun main() {
    // Stdout must carry only MCP messages, so anything else that prints goes to stderr.
    val messages = System.out
    System.setOut(System.err)

    val transport = StdioServerTransport(System.`in`.asSource().buffered(), messages.asSink().buffered())
    val closed = Job()
    transport.onClose { closed.complete() }

    runBlocking {
        createCalculatorServer().createSession(transport)
        closed.join()
    }
}
