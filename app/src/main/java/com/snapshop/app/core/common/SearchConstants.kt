package com.snapshop.app.core.common

import com.snapshop.app.core.model.SearchLocation

object SearchConstants {
    const val DEFAULT_LATITUDE = "28.6139"
    const val DEFAULT_LONGITUDE = "77.2090"
    const val DEFAULT_LOCATION = "New Delhi, India"

    val defaultLocation = SearchLocation(
        latitude = DEFAULT_LATITUDE,
        longitude = DEFAULT_LONGITUDE,
        locationLabel = DEFAULT_LOCATION,
    )
}
