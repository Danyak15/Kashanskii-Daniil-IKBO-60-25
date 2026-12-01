package org.example

import org.antlr.v4.runtime.BaseErrorListener
import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.RecognitionException
import org.antlr.v4.runtime.Recognizer
import org.example.parser.ConfigLexer
import org.example.parser.ConfigParser
import java.nio.charset.StandardCharsets
import java.nio.file.Path

private const val REQUIRED_ARGUMENTS = 1

/**
 * Запускает транслятор конфигурационного языка.
 *
 * @param args путь к входному файлу
 */
fun main(args: Array<String>) {
    if (args.size != REQUIRED_ARGUMENTS) {
        System.err.println("Usage: <program> <config-file>")
        return
    }

    val tree = parseInput(args[0]) ?: return

    val result = try {
        val values = ConfigEvaluator().visit(tree)
        JsonExporter.generate(values)
    } catch (e: Exception) {
        System.err.println("Translation error: ${e.message}")
        return
    }

    println(result)
}

/**
 * Читает конфигурацию и строит дерево разбора ANTLR.
 *
 * @param path путь к конфигурационному файлу
 * @return дерево разбора или null при ошибке
 */
private fun parseInput(path: String): ConfigParser.ConfigContext? {
    val input = try {
        CharStreams.fromPath(Path.of(path), StandardCharsets.UTF_8)
    } catch (e: Exception) {
        System.err.println("File error: ${e.message}")
        return null
    }

    val errors = SyntaxErrorListener()

    val lexer = ConfigLexer(input).apply {
        removeErrorListeners()
        addErrorListener(errors)
    }

    val parser = ConfigParser(CommonTokenStream(lexer)).apply {
        removeErrorListeners()
        addErrorListener(errors)
    }

    val tree = parser.config()
    return if (errors.hasErrors) null else tree
}

/** Обрабатывает ошибки лексического и синтаксического анализа. */
private class SyntaxErrorListener : BaseErrorListener() {
    var hasErrors = false
        private set

    override fun syntaxError(
        recognizer: Recognizer<*, *>?,
        offendingSymbol: Any?,
        line: Int,
        charPositionInLine: Int,
        msg: String?,
        e: RecognitionException?
    ) {
        hasErrors = true
        System.err.println("Syntax error at $line:${charPositionInLine + 1}: $msg")
    }
}