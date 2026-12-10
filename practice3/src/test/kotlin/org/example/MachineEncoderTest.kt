package org.example

import kotlin.test.Test
import kotlin.test.assertContentEquals

/** Проверяет кодирование команд по спецификации УВМ. */
class MachineCodeEncoderTest {
    @Test
    fun encodesPush() {
        val instruction = Instruction(83, 378)

        val expected = byteArrayOf(
            0x53, 0xBD.toByte(), 0x00, 0x00
        )

        assertContentEquals(
            expected, MachineCodeEncoder.encode(instruction)
        )
    }

    @Test
    fun encodesLoad() {
        val instruction = Instruction(117, 300)

        val expected = byteArrayOf(
            0x75, 0x96.toByte(), 0x00
        )

        assertContentEquals(
            expected, MachineCodeEncoder.encode(instruction)
        )
    }

    @Test
    fun encodesStore() {
        val instruction = Instruction(57, 456)

        val expected = byteArrayOf(
            0x39, 0xE4.toByte(), 0x00
        )

        assertContentEquals(
            expected, MachineCodeEncoder.encode(instruction)
        )
    }

    @Test
    fun encodesSqrt() {
        val instruction = Instruction(34)

        val expected = byteArrayOf(0x22)

        assertContentEquals(
            expected, MachineCodeEncoder.encode(instruction)
        )
    }
}