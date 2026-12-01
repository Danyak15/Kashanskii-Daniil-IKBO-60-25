package org.example

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonPrimitive
import org.example.parser.ConfigBaseVisitor
import org.example.parser.ConfigParser

/** Преобразует дерево разбора ANTLR в значения Kotlin. */
class ConfigEvaluator : ConfigBaseVisitor<Any>() {
    private val constants = linkedMapOf<String, Any>()

    /** Обрабатывает конфигурацию и возвращает объявленные константы. */
    override fun visitConfig(ctx: ConfigParser.ConfigContext): Any {
        for (declaration in ctx.declaration()) {
            visit(declaration)
        }

        return constants
    }

    /** Вычисляет значение и сохраняет объявленную константу. */
    override fun visitDeclaration(ctx: ConfigParser.DeclarationContext): Any {
        val name = ctx.NAME().text

        require(name !in constants) {
            "Constant already declared: $name"
        }

        val value = visit(ctx.value())
        constants[name] = value

        return value
    }

    /** Преобразует значение из дерева разбора в объект Kotlin. */
    override fun visitValue(ctx: ConfigParser.ValueContext): Any {
        ctx.NUMBER()?.let {
            return it.text.toLong()
        }

        ctx.STRING()?.let {
            return Json.parseToJsonElement(it.text).jsonPrimitive.content
        }

        ctx.dictionary()?.let {
            return visit(it)
        }

        ctx.expression()?.let {
            return visit(it)
        }

        error("Unsupported value")
    }

    /** Формирует словарь, рекурсивно обрабатывая его элементы. */
    override fun visitDictionary(ctx: ConfigParser.DictionaryContext): Any {
        val fields = linkedMapOf<String, Any>()

        for (entry in ctx.entry()) {
            val name = entry.NAME().text

            require(name !in fields) {
                "Duplicate dictionary key: $name"
            }

            fields[name] = visit(entry.value())
        }

        return fields
    }

    /** Вычисляет постфиксное выражение с помощью стека. */
    override fun visitExpression(ctx: ConfigParser.ExpressionContext): Any {
        val stack = ArrayDeque<Any>()

        for (item in ctx.expressionItem()) {
            if (!pushOperand(item, stack)) {
                applyOperator(item.text, stack)
            }
        }

        return stack.singleOrNull()
            ?: error("Expression must produce exactly one value")
    }

    /** Добавляет операнд в стек, если элемент является значением. */
    private fun pushOperand(
        item: ConfigParser.ExpressionItemContext,
        stack: ArrayDeque<Any>
    ): Boolean {
        val value: Any = when {
            item.NUMBER() != null -> item.NUMBER().text.toLong()

            item.STRING() != null -> {
                Json.parseToJsonElement(item.STRING().text).jsonPrimitive.content
            }

            item.NAME() != null -> {
                val name = item.NAME().text
                constants[name] ?: error("Unknown constant: $name")
            }

            item.expression() != null -> visit(item.expression())

            else -> return false
        }

        stack.addLast(value)
        return true
    }

    /** Выполняет оператор или функцию постфиксного выражения. */
    private fun applyOperator(operator: String, stack: ArrayDeque<Any>) {
        when (operator) {
            "+", "-" -> applyArithmetic(stack, operator)
            "print()" -> applyPrint(stack)
            "ord()" -> applyOrd(stack)
            else -> error("Unsupported expression item: $operator")
        }
    }

    /** Выполняет арифметическую операцию над двумя элементами стека. */
    private fun applyArithmetic(stack: ArrayDeque<Any>, operator: String) {
        require(stack.size >= OPERAND_COUNT) {
            "Not enough operands for operator $operator"
        }

        val right = stack.removeLast()
        val left = stack.removeLast()

        require(left is Long && right is Long) {
            "Operator $operator requires numbers"
        }

        val result = when (operator) {
            "+" -> Math.addExact(left, right)
            "-" -> Math.subtractExact(left, right)
            else -> error("Unknown operator: $operator")
        }

        stack.addLast(result)
    }

    /** Выводит верхний элемент стека, сохраняя его значение. */
    private fun applyPrint(stack: ArrayDeque<Any>) {
        require(stack.isNotEmpty()) {
            "print() requires one operand"
        }

        System.err.println(stack.last())
    }

    /** Преобразует один символ Unicode в его числовой код. */
    private fun applyOrd(stack: ArrayDeque<Any>) {
        require(stack.isNotEmpty()) {
            "ord() requires one operand"
        }

        val value = stack.removeLast()

        require(value is String) {
            "ord() requires a string"
        }

        require(value.codePointCount(0, value.length) == SINGLE_CODE_POINT) {
            "ord() requires exactly one Unicode character"
        }

        stack.addLast(value.codePointAt(0).toLong())
    }

    private companion object {
        const val OPERAND_COUNT = 2
        const val SINGLE_CODE_POINT = 1
    }
}
