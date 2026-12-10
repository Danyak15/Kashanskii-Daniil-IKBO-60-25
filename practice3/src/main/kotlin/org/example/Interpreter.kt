package org.example

import kotlin.math.sqrt

/** Выполняет машинные команды учебной виртуальной машины. */
class Interpreter(private val program: ByteArray) {
    private val memory = IntArray(MEMORY_SIZE)
    private val stack = ArrayDeque<Int>()

    /** Последовательно декодирует и выполняет команды программы. */
    fun execute() {
        var position = 0

        while (position < program.size) {
            val instruction = MachineCodeDecoder.decode(program, position)

            executeInstruction(instruction)

            position += MachineCodeEncoder.sizeOf(instruction.a)
        }
    }

    /** Выполняет отдельную команду УВМ. */
    private fun executeInstruction(instruction: Instruction) {
        val argument = instruction.b ?: 0

        when (instruction.a) {
            Assembler.PUSH_OPCODE -> {
                stack.addLast(argument)
            }

            Assembler.LOAD_OPCODE -> {
                val address = pop() + argument
                stack.addLast(readMemory(address))
            }

            Assembler.STORE_OPCODE -> {
                writeMemory(argument, pop())
            }

            Assembler.SQRT_OPCODE -> {
                val address = pop()
                val value = readMemory(address)
                stack.addLast(sqrt(value.toDouble()).toInt())
            }

            else -> error("Unknown opcode: ${instruction.a}")
        }
    }

    /** Извлекает верхний элемент стека. */
    private fun pop(): Int {
        return stack.removeLastOrNull()
            ?: error("Stack is empty")
    }

    /** Читает значение из памяти данных. */
    private fun readMemory(address: Int): Int {
        require(address in memory.indices) {
            "Invalid memory address: $address"
        }

        return memory[address]
    }

    /** Записывает значение в память данных. */
    private fun writeMemory(address: Int, value: Int) {
        require(address in memory.indices) {
            "Invalid memory address: $address"
        }

        memory[address] = value
    }

    /** Формирует CSV-дамп указанного диапазона памяти. */
    fun dump(range: IntRange): String {
        require(
            !range.isEmpty() &&
                    range.first in memory.indices &&
                    range.last in memory.indices
        ) {
            "Invalid memory range: $range"
        }

        return buildString {
            appendLine("address,value")

            for (address in range) {
                appendLine("$address,${readMemory(address)}")
            }
        }
    }

    private companion object {
        const val MEMORY_SIZE = 2048
    }
}