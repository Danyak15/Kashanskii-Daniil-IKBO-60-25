package org.example

/** Преобразует текстовые команды в промежуточное представление. */
object Assembler {
    private const val PUSH_OPCODE = 83
    private const val LOAD_OPCODE = 117
    private const val STORE_OPCODE = 57
    private const val SQRT_OPCODE = 34

    private const val MAX_CONSTANT = 4194303
    private const val MAX_OFFSET = 8191
    private const val MAX_ADDRESS = 2047

    private const val COMMAND_WITH_ARGUMENT = 2
    private const val COMMAND_WITHOUT_ARGUMENT = 1

    private val spaces = Regex("\\s+")

    /**
     * Преобразует строки программы в список команд.
     *
     * @param lines строки исходной программы
     * @return список команд УВМ
     */
    fun assemble(lines: List<String>): List<Instruction> {
        return lines
            .filter { it.isNotBlank() }
            .map { parseInstruction(it.trim()) }
    }

    /**
     * Разбирает отдельную текстовую команду.
     *
     * @param line текст команды
     * @return промежуточное представление команды
     */
    private fun parseInstruction(line: String): Instruction {
        val parts = line.split(spaces)

        return when (parts[0]) {
            "PUSH" -> Instruction(
                PUSH_OPCODE, parseArgument(parts, MAX_CONSTANT)
            )

            "LOAD" -> Instruction(
                LOAD_OPCODE, parseArgument(parts, MAX_OFFSET)
            )

            "STORE" -> Instruction(
                STORE_OPCODE, parseArgument(parts, MAX_ADDRESS)
            )

            "SQRT" -> {
                require(parts.size == COMMAND_WITHOUT_ARGUMENT) {
                    "SQRT does not accept arguments"
                }
                Instruction(SQRT_OPCODE)
            }

            else -> error("Unknown instruction: ${parts[0]}")
        }
    }

    /**
     * Проверяет и преобразует аргумент команды.
     *
     * @param parts элементы текстовой команды
     * @param maxValue максимальное значение аргумента
     * @return числовое значение аргумента
     */
    private fun parseArgument(parts: List<String>, maxValue: Int): Int {
        require(parts.size == COMMAND_WITH_ARGUMENT) {
            "${parts[0]} requires one argument"
        }

        val value = parts[1].toIntOrNull()
            ?: error("Invalid argument: ${parts[1]}")

        require(value in 0..maxValue) {
            "Argument must be between 0 and $maxValue"
        }

        return value
    }
}