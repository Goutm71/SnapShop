package com.snapshop.app.core.network

import com.snapshop.app.core.common.HttpErrorParser

internal object UnauthorizedSessionHandler {
    @Volatile
    private var sessionManager: SessionManager? = null

    fun bind(manager: SessionManager) {
        sessionManager = manager
    }

    fun handleIfNeeded(throwable: Throwable) {
        if (HttpErrorParser.isUnauthorized(throwable)) {
            sessionManager?.clearSessionOnUnauthorized()
        }
    }

    fun handleIfNeeded(statusCode: Int) {
        if (HttpErrorParser.isUnauthorizedStatus(statusCode)) {
            sessionManager?.clearSessionOnUnauthorized()
        }
    }
}
