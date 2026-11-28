package com.example.progr3ss.network

import com.google.gson.JsonParser
import retrofit2.Response

fun <T> Response<T>.bodyOrThrow(fallbackMessage: String): T {
    if (isSuccessful) {
        return body() ?: error("Empty response from server")
    }
    error(parseErrorMessage(this, fallbackMessage))
}

private fun parseErrorMessage(response: Response<*>, fallbackMessage: String): String {
    val raw = runCatching { response.errorBody()?.string() }.getOrNull()
    if (!raw.isNullOrBlank()) {
        val message = runCatching {
            val el = JsonParser.parseString(raw).asJsonObject.get("message")
            if (el.isJsonArray) el.asJsonArray.joinToString(", ") { it.asString }
            else el.asString
        }.getOrNull()
        if (!message.isNullOrBlank()) return message
    }
    return "$fallbackMessage (${response.code()})"
}