package org.example

/**
 * Промежуточное представление команды УВМ.
 *
 * @property a код операции
 * @property b аргумент команды
 */
data class Instruction(
    val a: Int,
    val b: Int? = null
) {
    /** Возвращает поля команды в формате спецификации УВМ. */
    override fun toString(): String {
        return if (b == null) "A=$a" else "A=$a, B=$b"
    }
}