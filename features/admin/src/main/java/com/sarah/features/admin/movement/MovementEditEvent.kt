package com.sarah.features.admin.movement

import android.net.Uri

sealed class MovementEditEvent {
    data class OnNameChange(val name: String) : MovementEditEvent()
    data class OnImageSelected(val uri: Uri?) : MovementEditEvent()
    data class OnNotesChange(val notes: String) : MovementEditEvent()
    data object OnSaveClick : MovementEditEvent()
    data object OnBackClick : MovementEditEvent()
}
