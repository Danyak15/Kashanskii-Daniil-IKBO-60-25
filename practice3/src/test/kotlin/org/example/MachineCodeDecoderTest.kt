package org.example

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Проверяет декодирование машинных команд. */
class MachineCodeDecoderTest {
    @Test
    fun decodesSpecification() {
        val program = byteArrayOf(
            0x53, 0xBD.toByte(), 0x00, 0x00,
            0x75, 0x96.toByte(), 0x00,
            0x39, 0xE4.toByte(), 0x00,
            0x22
        )

        assertEquals(
            Instruction(83, 378),
            MachineCodeDecoder.decode(program, 0)
        )

        assertEquals(
            Instruction(117, 300),
            MachineCodeDecoder.decode(program, 4)
        )

        assertEquals(
            Instruction(57, 456),
            MachineCodeDecoder.decode(program, 7)
        )

        assertEquals(
            Instruction(34),
            MachineCodeDecoder.decode(program, 10)
        )
    }

    @Test
    fun decodesOddArgument() {
        val program = byteArrayOf(
            0xD3.toByte(), 0xBD.toByte(), 0x00, 0x00
        )

        assertEquals(
            Instruction(83, 379),
            MachineCodeDecoder.decode(program, 0)
        )
    }

    @Test
    fun rejectsIncompleteInstruction() {
        val program = byteArrayOf(0x53)

        assertFailsWith<IllegalArgumentException> {
            MachineCodeDecoder.decode(program, 0)
        }
    }
}