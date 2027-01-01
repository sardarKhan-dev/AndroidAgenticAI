package calculator

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import java.io.File

fun json(text: String): JsonObject = Json.parseToJsonElement(text).jsonObject

/** Turns the short form in evals.md, such as `add 2 3`, into the full request. */
fun fullRequest(text: String): String {
    if (text.startsWith("{")) return text
    val words = text.split(" ")
    return """{"operation": "${words.first()}", "numbers": [${words.drop(1).joinToString { "\"$it\"" }}]}"""
}

/** The table rows in a Markdown file whose first cell starts with [id]. */
fun rows(file: File, id: String): List<List<String>> = file.readLines()
    .filter { it.startsWith("| $id") }
    .map { row -> row.removeSurrounding("|").split("|").map { it.trim().removeSurrounding("`") } }
    .ifEmpty { error("no $id rows in $file") }
