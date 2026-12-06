package utils

import java.time.LocalDate
import java.time.format.DateTimeParseException

fun readValidCollectionDate(prompt: String): LocalDate? {
    val input = readNextLine(prompt)?.trim() ?: return null

    return try {
        LocalDate.parse(input)
    } catch (e: DateTimeParseException) {
        println("Enter a valid collection date, e.g. 2026-12-10")
        null
    }
}