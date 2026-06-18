package com.snapshop.app.feature.camera

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CameraModule {

    @Binds
    @Singleton
    abstract fun bindCameraPermissionManager(
        impl: DefaultCameraPermissionManager,
    ): CameraPermissionManager

    @Binds
    @Singleton
    abstract fun bindCameraCaptureManager(
        impl: DefaultCameraCaptureManager,
    ): CameraCaptureManager
}
