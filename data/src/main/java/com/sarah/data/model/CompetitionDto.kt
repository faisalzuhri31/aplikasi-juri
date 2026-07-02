package com.sarah.data.model

import com.google.firebase.firestore.DocumentId
import java.util.Date

data class CompetitionDto(
    @DocumentId
    val id        : String  = "",
    val name      : String  = "",
    val date      : Date?   = null,
    val isActive  : Boolean = true,
    val createdAt : Date?   = null,
)