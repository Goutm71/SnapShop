package com.snapshop.wear.shared

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class WearSearchItem(
    val id: String,
    val title: String,
    val productUrl: String = "",
    val timestamp: Long = 0L,
)

@Serializable
data class WearSearchHistoryPayload(
    val searches: List<WearSearchItem> = emptyList(),
    val isAuthenticated: Boolean = false,
)

@Serializable
data class WearSessionPayload(
    val isAuthenticated: Boolean = false,
    val userName: String = "",
)

object WearPayloadCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encodeSearchHistory(payload: WearSearchHistoryPayload): String =
        json.encodeToString(payload)

    fun decodeSearchHistory(raw: String?): WearSearchHistoryPayload =
        raw?.let {
            runCatching { json.decodeFromString<WearSearchHistoryPayload>(it) }.getOrNull()
        } ?: WearSearchHistoryPayload()

    fun encodeSession(payload: WearSessionPayload): String =
        json.encodeToString(payload)

    fun decodeSession(raw: String?): WearSessionPayload =
        raw?.let {
            runCatching { json.decodeFromString<WearSessionPayload>(it) }.getOrNull()
        } ?: WearSessionPayload()
}
