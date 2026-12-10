package org.example

/** Преобразует машинный код в промежуточное представление. */
object MachineCodeDecoder {
    private const val OPCODE_MASK = 0x7F
    private const val BYTE_MASK = 0xFF

    /**
     * Декодирует команду по указанной позиции в программе.
     *
     * @param program машинный код программы
     * @param position позиция первого байта команды
     * @return промежуточное представление команды
     */
    fun decode(program: ByteArray, position: Int): Instruction {
        require(position in program.indices) {
            "Invalid instruction position: $position"
        }

        val opcode = program[position].toInt() and OPCODE_MASK
        val size = MachineCodeEncoder.sizeOf(opcode)

        require(size <= program.size - position) {
            "Incomplete instruction at position $position"
        }

        var packed = 0

        for (index in 0 until size) {
            val byte = program[position + index].toInt() and BYTE_MASK
            packed = packed or (byte shl (index * Byte.SIZE_BITS))
        }

        val value = packed ushr MachineCodeEncoder.OPCODE_BITS

        val argument = when (opcode) {
            Assembler.PUSH_OPCODE -> value and Assembler.MAX_CONSTANT
            Assembler.LOAD_OPCODE -> value and Assembler.MAX_OFFSET
            Assembler.STORE_OPCODE -> value and Assembler.MAX_ADDRESS
            Assembler.SQRT_OPCODE -> null
            else -> error("Unknown opcode: $opcode")
        }

        return Instruction(opcode, argument)
    }
}