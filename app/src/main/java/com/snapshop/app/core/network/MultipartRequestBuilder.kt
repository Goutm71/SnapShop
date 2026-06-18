package com.snapshop.app.core.network

import android.content.Context
import android.net.Uri
import com.snapshop.app.core.common.AppConstants
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

object MultipartRequestBuilder {

    fun imagePart(context: Context, uri: Uri): MultipartBody.Part {
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
        val extension = when {
            mimeType.contains("png", ignoreCase = true) -> "png"
            mimeType.contains("webp", ignoreCase = true) -> "webp"
            else -> "jpg"
        }
        val bytes = contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes()
        } ?: throw IllegalArgumentException("Unable to read image")

        if (bytes.size > AppConstants.MAX_CAPTURED_IMAGE_BYTES) {
            throw IllegalArgumentException("Image is too large to upload")
        }

        val body = bytes.toRequestBody(mimeType.toMediaType())
        return MultipartBody.Part.createFormData("image", "capture.$extension", body)
    }

    fun textPart(value: String): RequestBody =
        value.toRequestBody("text/plain".toMediaType())
}
