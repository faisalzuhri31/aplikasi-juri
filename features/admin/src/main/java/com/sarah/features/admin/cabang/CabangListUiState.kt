package com.sarah.features.admin.cabang

import com.sarah.domain.model.Cabang

data class CabangListUiState(
    val competitionId: String? = null,
    val cabangList: List<Cabang> = emptyList(),
    val newName: String = "",
    val isAdding: Boolean = false,
    val isLoading: Boolean = true
)
