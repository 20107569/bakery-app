package utils

/**
 * Prints a prompt and reads a line of text from the user.
 *
 * @param prompt The text to show before reading, empty by default.
 * @return the line entered, or `null` if there is no input.
 */
fun readNextLine(prompt: String = ""): String? {
    print(prompt)
    return readlnOrNull()
}

/**
 * Prints a prompt and reads a whole number from the user.
 *
 * @param prompt The text to show before reading, empty by default.
 * @return the number entered, or `null` if there is no input or it is not a valid number.
 */
fun readNextInt(prompt: String = ""): Int? {
    return readNextLine(prompt)?.trim()?.toIntOrNull()
}