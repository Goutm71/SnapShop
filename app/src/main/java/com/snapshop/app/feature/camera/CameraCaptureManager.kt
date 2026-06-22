package com.snapshop.app.feature.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.webkit.MimeTypeMap
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.LifecycleOwner
import android.graphics.Matrix
import android.media.ExifInterface
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.core.model.CapturedImageModel
import com.snapshop.app.core.util.DispatcherProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class CameraFlashMode {
    Off,
    On,
}

enum class CameraCaptureMode {
    Photo,
    // Reserved for future video support.
    Video,
}

interface CameraCaptureManager {
    suspend fun bindPreview(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        captureMode: CameraCaptureMode = CameraCaptureMode.Photo,
    ): Result<Unit>

    suspend fun capturePhoto(): Result<CapturedImageModel>

    suspend fun processGalleryImage(uri: Uri): Result<CapturedImageModel>

    suspend fun switchCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
    ): Result<Unit>

    fun toggleFlash(): CameraFlashMode

    fun currentFlashMode(): CameraFlashMode

    fun unbind()

    /** Releases CameraX on the next main-frame without blocking navigation teardown. */
    fun releaseAsync()
}

@Singleton
class DefaultCameraCaptureManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dispatchers: DispatcherProvider,
) : CameraCaptureManager {

    private var cameraProvider: ProcessCameraProvider? = null
    private var preview: Preview? = null
    private var imageCapture: ImageCapture? = null
    private var boundCamera: Camera? = null
    private var lensFacing: Int = CameraSelector.LENS_FACING_BACK
    private var flashMode: CameraFlashMode = CameraFlashMode.Off
    private var boundLifecycleOwner: LifecycleOwner? = null
    private var boundPreviewView: PreviewView? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun releaseAsync() {
        mainHandler.postDelayed({ unbind() }, 32L)
    }

    override suspend fun bindPreview(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        captureMode: CameraCaptureMode,
    ): Result<Unit> {
        return try {
            if (captureMode != CameraCaptureMode.Photo) {
                error("Only photo capture is supported currently.")
            }

            val provider = obtainCameraProvider()
            cameraProvider = provider
            boundLifecycleOwner = lifecycleOwner
            boundPreviewView = previewView

            val previewUseCase = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
                preview = it
            }

            val imageCaptureUseCase = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setFlashMode(flashMode.toImageCaptureFlashMode())
                .build()
                .also { imageCapture = it }

            provider.unbindAll()
            boundCamera = provider.bindToLifecycle(
                lifecycleOwner,
                buildCameraSelector(),
                previewUseCase,
                imageCaptureUseCase,
            )
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun capturePhoto(): Result<CapturedImageModel> = withContext(dispatchers.io) {
        runCatching {
            val capture = imageCapture ?: error("Camera is not ready.")
            val outputFile = createOutputFile()
            val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

            suspendCancellableCoroutine { continuation ->
                capture.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            val savedUri = outputFileResults.savedUri ?: Uri.fromFile(outputFile)
                            runCatching {
                                processCapturedFile(
                                    sourceFile = outputFile,
                                    uri = savedUri,
                                    mimeType = "image/jpeg",
                                )
                            }.fold(
                                onSuccess = { continuation.resume(it) },
                                onFailure = { continuation.resumeWithException(it) },
                            )
                        }

                        override fun onError(exception: ImageCaptureException) {
                            outputFile.delete()
                            continuation.resumeWithException(exception)
                        }
                    },
                )
            }
        }
    }

    override suspend fun processGalleryImage(uri: Uri): Result<CapturedImageModel> =
        withContext(dispatchers.io) {
            runCatching {
                val mimeType = resolveMimeType(uri)
                require(isSupportedMimeType(mimeType)) {
                    "Unsupported image format."
                }

                val sourceFile = copyUriToCache(uri, mimeType)
                processCapturedFile(
                    sourceFile = sourceFile,
                    uri = uri,
                    mimeType = mimeType,
                )
            }
        }

    override suspend fun switchCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
    ): Result<Unit> {
        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
            CameraSelector.LENS_FACING_FRONT
        } else {
            CameraSelector.LENS_FACING_BACK
        }
        return bindPreview(lifecycleOwner, previewView)
    }

    override fun toggleFlash(): CameraFlashMode {
        flashMode = when (flashMode) {
            CameraFlashMode.Off -> CameraFlashMode.On
            CameraFlashMode.On -> CameraFlashMode.Off
        }
        imageCapture?.flashMode = flashMode.toImageCaptureFlashMode()
        return flashMode
    }

    override fun currentFlashMode(): CameraFlashMode = flashMode

    override fun unbind() {
        cameraProvider?.unbindAll()
        preview = null
        imageCapture = null
        boundCamera = null
        boundLifecycleOwner = null
        boundPreviewView = null
    }

    private suspend fun obtainCameraProvider(): ProcessCameraProvider =
        suspendCancellableCoroutine { continuation ->
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener(
                {
                    try {
                        continuation.resume(future.get())
                    } catch (exception: Exception) {
                        continuation.resumeWithException(exception)
                    }
                },
                ContextCompat.getMainExecutor(context),
            )
        }

    private fun buildCameraSelector(): CameraSelector =
        CameraSelector.Builder()
            .requireLensFacing(lensFacing)
            .build()

    private fun createOutputFile(): File {
        val directory = File(context.cacheDir, AppConstants.CAMERA_CACHE_DIR).apply { mkdirs() }
        return File(directory, "capture_${UUID.randomUUID()}.jpg")
    }

    private fun copyUriToCache(uri: Uri, mimeType: String): File {
        val extension = extensionForMimeType(mimeType)
        val destination = createOutputFile().let { file ->
            File(file.parentFile, "${file.nameWithoutExtension}.$extension")
        }
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destination).use { output ->
                input.copyTo(output)
            }
        } ?: error("Unable to read selected image.")
        return destination
    }

    private fun processCapturedFile(
        sourceFile: File,
        uri: Uri,
        mimeType: String,
    ): CapturedImageModel {
        val compressedFile = compressIfNeeded(sourceFile, mimeType)
        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            compressedFile,
        )
        return CapturedImageModel(
            uri = contentUri,
            filePath = compressedFile.absolutePath,
            mimeType = mimeType,
            sizeBytes = compressedFile.length(),
        ).also {
            if (compressedFile.absolutePath != sourceFile.absolutePath) {
                sourceFile.delete()
            }
        }
    }

    private fun compressIfNeeded(file: File, mimeType: String): File {
        if (file.length() <= AppConstants.MAX_CAPTURED_IMAGE_BYTES) {
            return file
        }

        val orientation = try {
            val exif = ExifInterface(file.absolutePath)
            exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } catch (e: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }

        val rotationDegrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }

        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            ?: error("Unable to decode captured image.")

        val rotatedBitmap = if (rotationDegrees != 0) {
            val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated != bitmap) {
                bitmap.recycle()
            }
            rotated
        } else {
            bitmap
        }

        val format = when (mimeType.lowercase()) {
            "image/png" -> Bitmap.CompressFormat.PNG
            else -> Bitmap.CompressFormat.JPEG
        }

        var quality = 90
        var compressedBytes: ByteArray
        do {
            compressedBytes = java.io.ByteArrayOutputStream().use { stream ->
                rotatedBitmap.compress(format, quality, stream)
                stream.toByteArray()
            }
            quality -= 10
        } while (compressedBytes.size > AppConstants.MAX_CAPTURED_IMAGE_BYTES && quality > 10)

        if (compressedBytes.size > AppConstants.MAX_CAPTURED_IMAGE_BYTES) {
            rotatedBitmap.recycle()
            file.delete()
            error("Image exceeds the maximum allowed size of 5MB.")
        }

        FileOutputStream(file).use { it.write(compressedBytes) }
        rotatedBitmap.recycle()
        return file
    }

    private fun resolveMimeType(uri: Uri): String {
        val resolved = context.contentResolver.getType(uri)
        if (!resolved.isNullOrBlank()) return resolved

        val extension = MimeTypeMap.getFileExtensionFromUrl(uri.toString())
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
            ?: "image/jpeg"
    }

    private fun isSupportedMimeType(mimeType: String): Boolean =
        mimeType.equals("image/jpeg", ignoreCase = true) ||
            mimeType.equals("image/jpg", ignoreCase = true) ||
            mimeType.equals("image/png", ignoreCase = true)

    private fun extensionForMimeType(mimeType: String): String = when (mimeType.lowercase()) {
        "image/png" -> "png"
        else -> "jpg"
    }

    private fun CameraFlashMode.toImageCaptureFlashMode(): Int = when (this) {
        CameraFlashMode.Off -> ImageCapture.FLASH_MODE_OFF
        CameraFlashMode.On -> ImageCapture.FLASH_MODE_ON
    }
}
