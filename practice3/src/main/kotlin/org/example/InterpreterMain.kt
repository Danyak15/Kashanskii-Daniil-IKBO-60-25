package org.example

import java.io.File
import kotlin.system.exitProcess

/** Запускает интерпретатор УВМ. */
object InterpreterMain {
    private const val REQUIRED_ARGUMENTS = 3
    private const val RANGE_PARTS = 2

    /** Принимает аргументы, выполняет программу и сохраняет дамп. */
    @JvmStatic
    fun main(args: Array<String>) {
        if (args.size != REQUIRED_ARGUMENTS) {
            System.err.println("Usage: <input> <dump> <start..end>")
            exitProcess(1)
        }

        try {
            val (inputPath, dumpPath, rangeArg) = args
            val range = parseRange(rangeArg)

            val program = File(inputPath).readBytes()
            val interpreter = Interpreter(program)

            interpreter.execute()

            File(dumpPath).writeText(interpreter.dump(range))

            println("Memory dump saved: $dumpPath")
        } catch (e: Exception) {
            System.err.println("Interpreter error: ${e.message}")
            exitProcess(1)
        }
    }

    /** Преобразует строку в диапазон адресов памяти. */
    private fun parseRange(value: String): IntRange {
        val parts = value.split("..")

        require(parts.size == RANGE_PARTS) {
            "Memory range must have format start..end"
        }

        return parts[0].toInt()..parts[1].toInt()
    }
}