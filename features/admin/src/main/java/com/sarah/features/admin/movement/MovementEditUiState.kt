package com.sarah.features.admin.movement

import android.net.Uri

data class MovementEditUiState(
    val competitionId: String = "",
    val cabangId: String = "",
    val roundId: String = "",
    val movementId: String = "",
    val name: String = "",
    val imageBase64: String? = null,
    val selectedImageUri: Uri? = null,
    val adminNotes: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val order: Int = 0,
) {
    val isEditMode: Boolean get() = movementId.isNotBlank()
    val canSave: Boolean get() = name.isNotBlank() && (imageBase64 != null || selectedImageUri != null)
}
