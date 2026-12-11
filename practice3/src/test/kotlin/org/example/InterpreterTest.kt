package org.example

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Проверяет выполнение команд и формирование дампа памяти. */
class InterpreterTest {
    @Test
    fun copiesArray() {
        val lines = File("examples/copy.asm").readLines()
        val interpreter = runProgram(lines)

        assertEquals(
            "address,value\n100,10\n101,20\n102,30\n103,40\n",
            interpreter.dump(100..103)
        )

        assertEquals(
            "address,value\n200,10\n201,20\n202,30\n203,40\n",
            interpreter.dump(200..203)
        )
    }

    @Test
    fun rejectsEmptyStack() {
        assertFailsWith<IllegalStateException> {
            runProgram(listOf("STORE 100"))
        }
    }

    @Test
    fun rejectsInvalidAddress() {
        assertFailsWith<IllegalArgumentException> {
            runProgram(listOf("PUSH 2048", "LOAD 0"))
        }
    }

    @Test
    fun rejectsInvalidDumpRange() {
        val interpreter = Interpreter(byteArrayOf())

        assertFailsWith<IllegalArgumentException> {
            interpreter.dump(2047..2048)
        }
    }

    @Test
    fun calculatesSquareRoot() {
        val lines = File("examples/sqrt.asm").readLines()
        val interpreter = runProgram(lines)

        assertEquals(
            "address,value\n200,9\n",
            interpreter.dump(200..200)
        )
    }

    @Test
    fun calculatesNonPerfectSquareRoot() {
        val lines = listOf(
            "PUSH 10",
            "STORE 100",
            "PUSH 100",
            "SQRT",
            "STORE 200"
        )

        val interpreter = runProgram(lines)

        assertEquals(
            "address,value\n200,3\n",
            interpreter.dump(200..200)
        )
    }

    @Test
    fun calculatesSquareRootOfZero() {
        val lines = listOf(
            "PUSH 0",
            "STORE 100",
            "PUSH 100",
            "SQRT",
            "STORE 200"
        )

        val interpreter = runProgram(lines)

        assertEquals(
            "address,value\n200,0\n",
            interpreter.dump(200..200)
        )
    }

    @Test
    fun calculatesFirstVector() {
        assertVector(
            "tests/vector1.asm",
            listOf(1, 2, 3, 4, 5, 6, 7, 8)
        )
    }

    @Test
    fun calculatesSecondVector() {
        assertVector(
            "tests/vector2.asm",
            listOf(0, 9, 10, 11, 12, 13, 14, 15)
        )
    }

    @Test
    fun calculatesThirdVector() {
        assertVector(
            "tests/vector3.asm",
            listOf(1, 1, 2, 2, 3, 3, 4, 8)
        )
    }

    /** Проверяет результат вычислений над вектором. */
    private fun assertVector(path: String, expected: List<Int>) {
        val interpreter = runProgram(File(path).readLines())

        val expectedDump = buildString {
            appendLine("address,value")

            expected.forEachIndexed { index, value ->
                appendLine("${100 + index},$value")
            }
        }

        assertEquals(expectedDump, interpreter.dump(100..107))
    }

    /** Ассемблирует и выполняет тестовую программу. */
    private fun runProgram(lines: List<String>): Interpreter {
        val program = Assembler.assemble(lines)
            .flatMap { MachineCodeEncoder.encode(it).asIterable() }
            .toByteArray()

        return Interpreter(program).apply {
            execute()
        }
    }
}