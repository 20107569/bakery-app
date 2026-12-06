package utils

fun readNextLine(prompt: String = ""): String? {
    print(prompt)
    return readlnOrNull()
}

fun readNextInt(prompt: String = ""): Int? {
    return readNextLine(prompt)?.trim()?.toIntOrNull()
}