package org.example

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Проверяет трансляцию команд и обработку ошибок. */
class AssemblerTest {

    @Test
    fun assemblesSpecification() {
        val lines = listOf(
            "PUSH 378",
            "LOAD 300",
            "STORE 456",
            "SQRT"
        )

        val expected = listOf(
            Instruction(83, 378),
            Instruction(117, 300),
            Instruction(57, 456),
            Instruction(34)
        )

        assertEquals(expected, Assembler.assemble(lines))
    }

    @Test
    fun formatsInstruction() {
        assertEquals("A=83, B=378", Instruction(83, 378).toString())
        assertEquals("A=34", Instruction(34).toString())
    }

    @Test
    fun ignoresWhitespace() {
        val lines = listOf("", "  PUSH   378  ", " ", "SQRT")

        val expected = listOf(
            Instruction(83, 378),
            Instruction(34)
        )

        assertEquals(expected, Assembler.assemble(lines))
    }

    @Test
    fun rejectsUnknownInstruction() {
        assertFailsWith<IllegalStateException> {
            Assembler.assemble(listOf("UNKNOWN 10"))
        }
    }

    @Test
    fun rejectsMissingArgument() {
        assertFailsWith<IllegalArgumentException> {
            Assembler.assemble(listOf("PUSH"))
        }
    }

    @Test
    fun rejectsExtraArgument() {
        assertFailsWith<IllegalArgumentException> {
            Assembler.assemble(listOf("SQRT 10"))
        }
    }

    @Test
    fun rejectsInvalidNumber() {
        assertFailsWith<IllegalStateException> {
            Assembler.assemble(listOf("PUSH abc"))
        }
    }

    @Test
    fun rejectsOutOfRangeArguments() {
        val lines = listOf(
            "PUSH 4194304",
            "LOAD 8192",
            "STORE 2048",
            "PUSH -1"
        )

        for (line in lines) {
            assertFailsWith<IllegalArgumentException> {
                Assembler.assemble(listOf(line))
            }
        }
    }
}