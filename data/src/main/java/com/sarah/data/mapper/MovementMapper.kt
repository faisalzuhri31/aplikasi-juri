package com.sarah.data.mapper

import com.sarah.data.model.MovementDto
import com.sarah.domain.model.Movement

fun MovementDto.toDomain(): Movement = Movement(
    id = id,
    name = name,
    order = order,
    imageBase64 = imageBase64,
    adminNotes = adminNotes,
)