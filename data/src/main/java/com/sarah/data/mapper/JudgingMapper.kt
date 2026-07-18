package com.sarah.data.mapper

import com.sarah.data.model.JudgingSessionDto
import com.sarah.domain.model.JudgingSession

fun JudgingSessionDto.toDomain(id: String): JudgingSession = JudgingSession(
    id = id,
    name = name,
    order = order,
)