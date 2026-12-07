package utils

/** ANSI colour codes for styling console output. */
const val RESET = "\u001B[0m"
const val RED = "\u001B[31m"
const val GREEN = "\u001B[32m"

/** Prints a success message in green. */
fun printSuccess(message: String) = println("$GREEN$message$RESET")

/** Prints an error message in red. */
fun printError(message: String) = println("$RED$message$RESET")

