package com.sarah.domain.model

data class Competition(
    val id: String,
    val name: String,
    val date: Long,
    val isActive: Boolean,
    val createdAt: Long,
)