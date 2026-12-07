package utils

import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Prints a prompt and reads a date in `YYYY-MM-DD` format from the user.
 * Prints a message if the date is not valid.
 *
 * @param prompt The text to show before reading.
 * @return the date entered, or `null` if there is no input or the date is not valid.
 */
fun readValidCollectionDate(prompt: String): LocalDate? {
    val input = readNextLine(prompt)?.trim() ?: return null

    return try {
        LocalDate.parse(input)
    } catch (e: DateTimeParseException) {
        println("Enter a valid collection date, e.g. 2026-12-10")
        null
    }
}
