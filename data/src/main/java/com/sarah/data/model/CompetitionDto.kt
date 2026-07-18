package com.sarah.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import java.util.Date

data class CompetitionDto(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val date: Date? = null,
    @get:PropertyName("isActive")
    @set:PropertyName("isActive")
    var isActive: Boolean = true,
    val createdAt: Date? = null,
)