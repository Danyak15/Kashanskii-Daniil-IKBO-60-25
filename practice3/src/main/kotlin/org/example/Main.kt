package org.example

import java.io.File
import kotlin.system.exitProcess

private const val REQUIRED_ARGUMENTS = 3

/**
 * Запускает ассемблер.
 *
 * @param args входной файл, выходной файл и режим тестирования
 */
fun main(args: Array<String>) {
    if (args.size != REQUIRED_ARGUMENTS) {
        System.err.println("Usage: <input> <output> <test_mode>")
        exitProcess(1)
    }

    try {
        val (inputPath, outputPath, testModeArg) = args

        require(outputPath.isNotBlank()) {
            "Output path cannot be empty"
        }

        val testMode = testModeArg.toBooleanStrictOrNull()
            ?: error("Test mode must be true or false")

        val lines = File(inputPath).readLines(Charsets.UTF_8)
        val instructions = Assembler.assemble(lines)
        val machineCode = instructions.map { MachineCodeEncoder.encode(it) }

        File(outputPath).outputStream().use { output ->
            machineCode.forEach { output.write(it) }
        }

        println("Assembled instructions: ${instructions.size}")

        if (testMode) {
            machineCode.forEach { bytes ->
                println(bytes.joinToString(", ") { "0x%02X".format(it) })
            }
        }
    } catch (e: Exception) {
        System.err.println("Assembler error: ${e.message}")
        exitProcess(1)
    }
}