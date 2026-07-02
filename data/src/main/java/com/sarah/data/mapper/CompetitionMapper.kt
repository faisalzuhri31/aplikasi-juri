package com.sarah.data.mapper

import com.sarah.data.model.CompetitionDto
import com.sarah.domain.model.Competition

fun CompetitionDto.toDomain(): Competition = Competition(
    id = id,
    name = name,
    date = date?.time ?: 0L,
    isActive = isActive,
    createdAt = createdAt?.time ?: 0L,
)