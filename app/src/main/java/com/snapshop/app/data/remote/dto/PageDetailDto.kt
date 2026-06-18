package com.snapshop.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PageDetailDto(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
)
