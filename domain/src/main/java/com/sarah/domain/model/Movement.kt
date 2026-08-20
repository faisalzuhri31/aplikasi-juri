package com.sarah.domain.model

data class Movement(
    val id: String,
    val name: String,
    val order: Int,
    val imageBase64: String? = null,
    val adminNotes: String? = null,
)
