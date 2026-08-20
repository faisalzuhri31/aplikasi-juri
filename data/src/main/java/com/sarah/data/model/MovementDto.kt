package com.sarah.data.model

import com.google.firebase.firestore.DocumentId

data class MovementDto(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val order: Int = 0,
    val imageBase64: String? = null,
    val adminNotes: String? = null,
)