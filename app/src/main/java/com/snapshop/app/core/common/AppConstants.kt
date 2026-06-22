package com.snapshop.app.core.common

object AppConstants {
    const val DATASTORE_NAME = "snap_shop_preferences"
    const val KEY_DEVICE_TOKEN = "device_token"
    const val KEY_AUTH_TOKEN = "auth_token"
    const val KEY_USER_ID = "user_id"
    const val KEY_SELECTED_BOTTOM_NAV_TAB = "selected_bottom_nav_tab"
    const val MOCK_NETWORK_DELAY_MS = 800L
    const val HOME_MOCK_DELAY_MS = 1_500L
    const val SPLASH_DURATION_MS = 2_000L
    const val REGISTRATION_MOCK_DELAY_MS = 2_000L
    const val FORGOT_PASSWORD_MOCK_DELAY_MS = 2_000L

    const val OTP_LENGTH = 6
    const val OTP_EXPIRY_SECONDS = 300
    const val OTP_RESEND_DELAY_SECONDS = 60
    const val OTP_MAX_FAILURES = 3
    const val MOCK_RESET_OTP = "123456"
    const val MOCK_CURRENT_PASSWORD = "Password@123"

    const val MAX_CAPTURED_IMAGE_BYTES = 5L * 1024L * 1024L
    const val CAMERA_CACHE_DIR = "camera"
    const val SUPPORTED_IMAGE_MIME_TYPES = "image/jpeg,image/jpg,image/png"

    const val FREE_SEARCH_LIMIT = 10
    const val PREMIUM_SEARCH_LIMIT = 999

    /** Smallest-width breakpoint (sw600dp) used to distinguish phones from tablets. */
    const val TABLET_SMALLEST_WIDTH_DP = 600
}
