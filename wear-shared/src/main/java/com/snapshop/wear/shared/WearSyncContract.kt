package com.snapshop.wear.shared

object WearSyncContract {
    const val PHONE_APP_PACKAGE = "com.snapshop.app"
    const val PHONE_MAIN_ACTIVITY = "com.snapshop.app.MainActivity"

    const val CAPABILITY_PHONE_APP = "snapshop_phone_app"

    const val DATA_PATH_SEARCH_HISTORY = "/snapshop/search_history"
    const val DATA_PATH_SESSION = "/snapshop/session"

    const val DATA_KEY_PAYLOAD = "payload"
    const val DATA_KEY_TIMESTAMP = "timestamp"

    const val MESSAGE_OPEN_CAMERA = "/snapshop/message/open_camera"
    const val MESSAGE_OPEN_SEARCH_RESULT = "/snapshop/message/open_search_result"
    const val MESSAGE_OPEN_APP = "/snapshop/message/open_app"
    const val MESSAGE_SEARCH_COMPLETED = "/snapshop/message/search_completed"
    const val MESSAGE_PRODUCT_FOUND = "/snapshop/message/product_found"
    const val MESSAGE_RECOMMENDATION = "/snapshop/message/recommendation"

    const val MESSAGE_KEY_RESULT_ID = "result_id"
    const val MESSAGE_KEY_TITLE = "title"
    const val MESSAGE_KEY_BODY = "body"

    const val ACTION_OPEN_CAMERA = "com.snapshop.app.wear.OPEN_CAMERA"
    const val ACTION_OPEN_SEARCH_RESULT = "com.snapshop.app.wear.OPEN_SEARCH_RESULT"
    const val ACTION_OPEN_APP = "com.snapshop.app.wear.OPEN_APP"

    const val EXTRA_RESULT_ID = "result_id"
    const val EXTRA_TITLE = "title"

    const val MAX_RECENT_SEARCHES = 5
}
