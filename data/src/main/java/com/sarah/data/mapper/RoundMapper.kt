package com.sarah.data.mapper

import com.sarah.data.model.RoundDto
import com.sarah.domain.model.Round

fun RoundDto.toDomain(id: String): Round = Round(id = id, name = name, order = order)