package org.example

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Преобразует вычисленные значения конфигурации в JSON. */
object JsonExporter {
    private val json = Json {
        prettyPrint = true
    }

    /** Возвращает JSON-представление конфигурации. */
    fun generate(value: Any): String {
        val element = toJson(value)
        return json.encodeToString(JsonElement.serializer(), element)
    }

    /** Рекурсивно преобразует значения Kotlin в JSON. */
    private fun toJson(value: Any): JsonElement = when (value) {
        is Long -> JsonPrimitive(value)
        is String -> JsonPrimitive(value)
        is Map<*, *> -> convertDictionary(value)
        else -> error("Unsupported JSON value: ${value::class.simpleName}")
    }

    /** Преобразует словарь и его вложенные значения. */
    private fun convertDictionary(value: Map<*, *>): JsonObject {
        val fields = value.entries.associate { (key, entryValue) ->
            val name = key as? String
                ?: error("Dictionary key must be a string")
            val content = entryValue
                ?: error("Dictionary value cannot be null")

            name to toJson(content)
        }

        return JsonObject(fields)
    }
}