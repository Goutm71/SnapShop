package com.snapshop.app.data.mapper

import com.snapshop.app.core.network.ApiResponseStatus
import com.snapshop.app.core.model.PageContent
import com.snapshop.app.data.remote.dto.ApiResponseDto
import com.snapshop.app.data.remote.dto.PageDetailDto

fun ApiResponseDto<PageDetailDto>.toPageContent(): PageContent {
    ApiResponseStatus.validateOrThrow(statusCode, message)
    val page = data ?: throw IllegalStateException(message)
    return PageContent(
        title = page.title,
        descriptionHtml = page.description,
    )
}
