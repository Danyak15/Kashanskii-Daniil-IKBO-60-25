package org.example

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import org.antlr.v4.runtime.BaseErrorListener
import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.RecognitionException
import org.antlr.v4.runtime.Recognizer
import org.example.parser.ConfigLexer
import org.example.parser.ConfigParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Проверяет трансляцию конфигураций и обработку ошибок. */
class ConfigEvaluatorTest {
    @Test
    fun parsesNumbersAndStrings() {
        val actual = translate("""
            def PORT = 8080;
            def HOST = "localhost";
        """.trimIndent())

        assertJson("""{"PORT":8080,"HOST":"localhost"}""", actual)
    }

    @Test
    fun parsesNestedDictionaries() {
        val actual = translate("""
            def SERVER = {
                host -> "localhost".
                database -> {
                    port -> 5432.
                }.
            };
        """.trimIndent())

        assertJson(
            """{"SERVER":{"host":"localhost","database":{"port":5432}}}""",
            actual
        )
    }

    @Test
    fun ignoresMultilineComments() {
        val actual = translate("""
            #=
            This is a comment
            =#
            def A = 10;
        """.trimIndent())

        assertJson("""{"A":10}""", actual)
    }

    @Test
    fun evaluatesArithmetic() {
        val actual = translate("""
            def A = 10;
            def B = ![A 5 +];
            def C = ![B 3 -];
        """.trimIndent())

        assertJson("""{"A":10,"B":15,"C":12}""", actual)
    }

    @Test
    fun evaluatesNestedExpressions() {
        val actual = translate("""
            def RESULT = ![![10 5 +] 2 -];
        """.trimIndent())

        assertJson("""{"RESULT":13}""", actual)
    }

    @Test
    fun evaluatesOrdFunction() {
        val actual = translate("""
            def CODE = !["A" ord()];
        """.trimIndent())

        assertJson("""{"CODE":65}""", actual)
    }

    @Test
    fun evaluatesPrintFunction() {
        val actual = translate("""
            def MESSAGE = !["Hello" print()];
        """.trimIndent())

        assertJson("""{"MESSAGE":"Hello"}""", actual)
    }

    @Test
    fun rejectsDuplicateConstants() {
        assertFailsWith<IllegalArgumentException> {
            translate("""
                def A = 10;
                def A = 20;
            """.trimIndent())
        }
    }

    @Test
    fun rejectsUnknownConstants() {
        assertFailsWith<IllegalStateException> {
            translate("def A = ![UNKNOWN 1 +];")
        }
    }

    @Test
    fun rejectsInvalidSyntax() {
        assertFailsWith<IllegalArgumentException> {
            translate("def A = ;")
        }
    }

    @Test
    fun rejectsMissingOperands() {
        assertFailsWith<IllegalArgumentException> {
            translate("def A = ![10 +];")
        }
    }

    @Test
    fun parsesEmptyDictionary() {
        val actual = translate("def EMPTY = {};")
        assertJson("""{"EMPTY":{}}""", actual)
    }

    @Test
    fun rejectsDuplicateDictionaryKeys() {
        assertFailsWith<IllegalArgumentException> {
            translate("""
            def SERVER = {
                port -> 8080.
                port -> 9090.
            };
        """.trimIndent())
        }
    }

    @Test
    fun rejectsArithmeticWithStrings() {
        assertFailsWith<IllegalArgumentException> {
            translate("""def A = !["Hello" 5 +];""")
        }
    }

    @Test
    fun rejectsOrdWithMultipleCharacters() {
        assertFailsWith<IllegalArgumentException> {
            translate("""def CODE = !["ABC" ord()];""")
        }
    }

    @Test
    fun rejectsOrdWithoutOperand() {
        assertFailsWith<IllegalArgumentException> {
            translate("def CODE = ![ord()];")
        }
    }

    @Test
    fun rejectsExtraOperands() {
        assertFailsWith<IllegalStateException> {
            translate("def A = ![10 20];")
        }
    }

    @Test
    fun rejectsArithmeticOverflow() {
        assertFailsWith<ArithmeticException> {
            translate("def A = ![9223372036854775807 1 +];")
        }
    }

    private fun assertJson(expected: String, actual: JsonElement) {
        assertEquals(Json.parseToJsonElement(expected), actual)
    }

    private fun translate(source: String): JsonElement {
        val errors = object : BaseErrorListener() {
            var count = 0

            override fun syntaxError(
                recognizer: Recognizer<*, *>?,
                offendingSymbol: Any?,
                line: Int,
                charPositionInLine: Int,
                msg: String?,
                e: RecognitionException?
            ) {
                count++
            }
        }

        val lexer = ConfigLexer(CharStreams.fromString(source))
        lexer.removeErrorListeners()
        lexer.addErrorListener(errors)

        val parser = ConfigParser(CommonTokenStream(lexer))
        parser.removeErrorListeners()
        parser.addErrorListener(errors)

        val tree = parser.config()
        require(errors.count == 0) {
            "Syntax errors: ${errors.count}"
        }

        val values = ConfigEvaluator().visit(tree)
        return Json.parseToJsonElement(JsonExporter.generate(values))
    }
}