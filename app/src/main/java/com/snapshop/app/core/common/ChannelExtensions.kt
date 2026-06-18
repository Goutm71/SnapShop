package com.snapshop.app.core.common

import kotlinx.coroutines.channels.Channel

/** Non-blocking UI event delivery — avoids a coroutine frame before navigation. */
fun <T> Channel<T>.sendUiEvent(event: T) {
    trySend(event)
}
