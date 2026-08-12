package com.sarah.domain.model

data class Competition(
    val id: String,
    val date: Long,
    val isActive: Boolean,
    val createdAt: Long,
)