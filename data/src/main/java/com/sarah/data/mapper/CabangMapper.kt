package com.sarah.data.mapper

import com.sarah.data.model.CabangDto
import com.sarah.domain.model.Cabang

fun CabangDto.toDomain(id: String): Cabang = Cabang(id = id, name = name, order = order)