package org.example

/** Преобразует команды УВМ в машинный код. */
object MachineCodeEncoder {
    const val OPCODE_BITS = 7

    private const val PUSH_SIZE = 4
    private const val LOAD_SIZE = 3
    private const val STORE_SIZE = 3
    private const val SQRT_SIZE = 1

    /** Возвращает размер команды в байтах по коду операции. */
    fun sizeOf(opcode: Int): Int {
        return when (opcode) {
            Assembler.PUSH_OPCODE -> PUSH_SIZE
            Assembler.LOAD_OPCODE -> LOAD_SIZE
            Assembler.STORE_OPCODE -> STORE_SIZE
            Assembler.SQRT_OPCODE -> SQRT_SIZE
            else -> error("Unknown opcode: $opcode")
        }
    }

    /** Кодирует команду в последовательность байтов. */
    fun encode(instruction: Instruction): ByteArray {
        val size = sizeOf(instruction.a)

        val packed = instruction.a or
                ((instruction.b ?: 0) shl OPCODE_BITS)

        return ByteArray(size) { index ->
            (packed ushr (index * Byte.SIZE_BITS)).toByte()
        }
    }
}