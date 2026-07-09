package com.snapshop.app.data.remote.dto

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type

class FlexibleApiMessageDeserializer : JsonDeserializer<String> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext,
    ): String = parseApiMessage(json)

    companion object {
        fun parseApiMessage(json: JsonElement?): String {
            if (json == null || json.isJsonNull) return ""

            return when {
                json.isJsonPrimitive -> json.asString
                json.isJsonArray -> json.asJsonArray
                    .mapNotNull { element ->
                        when {
                            element.isJsonPrimitive -> element.asString
                            element.isJsonObject -> {
                                element.asJsonObject.get("message")?.let { nested ->
                                    if (nested.isJsonPrimitive) nested.asString else null
                                }
                            }
                            else -> null
                        }
                    }
                    .filter { it.isNotBlank() }
                    .joinToString("\n")
                else -> ""
            }
        }
    }
}
