package com.snapshop.app.core.location

import com.snapshop.app.core.model.SearchLocation

interface LocationProvider {
    suspend fun getSearchLocation(): SearchLocation
}
