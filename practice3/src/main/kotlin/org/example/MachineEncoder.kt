package org.example

/** Преобразует команды УВМ в машинный код. */
object MachineCodeEncoder {
    private const val OPCODE_BITS = 7

    private const val PUSH_SIZE = 4
    private const val LOAD_SIZE = 3
    private const val STORE_SIZE = 3
    private const val SQRT_SIZE = 1

    /**
     * Кодирует команду в последовательность байтов.
     *
     * @param instruction промежуточное представление команды
     * @return машинный код команды
     */
    fun encode(instruction: Instruction): ByteArray {
        val size = when (instruction.a) {
            Assembler.PUSH_OPCODE -> PUSH_SIZE
            Assembler.LOAD_OPCODE -> LOAD_SIZE
            Assembler.STORE_OPCODE -> STORE_SIZE
            Assembler.SQRT_OPCODE -> SQRT_SIZE
            else -> error("Unknown opcode: ${instruction.a}")
        }

        val packed = instruction.a or
                ((instruction.b ?: 0) shl OPCODE_BITS)

        return ByteArray(size) { index ->
            (packed ushr (index * Byte.SIZE_BITS)).toByte()
        }
    }
}