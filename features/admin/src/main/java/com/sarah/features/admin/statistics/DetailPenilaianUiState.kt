package com.sarah.features.admin.statistics

import com.sarah.domain.model.DetailPenilaianData
import com.sarah.domain.model.GerakanDetailModel
import com.sarah.domain.model.PesertaSummaryModel
import com.sarah.domain.model.SessionFilter

data class DetailPenilaianUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val data: DetailPenilaianData? = null,
    val selectedPesertaId: String? = null,
    val expandedNotesMovementIds: Set<String> = emptySet(),
    val sessionFilter: SessionFilter = SessionFilter.SEMUA,
    val sortBy: SortBy = SortBy.RANKING
)

enum class SortBy {
    RANKING,
    NAMA
}
