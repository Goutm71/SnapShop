package com.snapshop.app.feature.profile.edit

import com.snapshop.app.core.model.User

data class EditProfileUiState(
    val user: User? = null,
    val name: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isUploadingImage: Boolean = false,
    val errorMessage: String? = null,
    val nameError: String? = null,
    val emailError: String? = null,
    val mobileNumberError: String? = null,
)
