package com.sarah.features.admin.statistics

import com.sarah.domain.model.SessionFilter

sealed class DetailPenilaianEvent {
    data class OnPesertaTap(val pesertaId: String) : DetailPenilaianEvent()
    data object OnExpandedPesertaClose : DetailPenilaianEvent()
    data class OnSessionFilterChange(val filter: SessionFilter) : DetailPenilaianEvent()
    data class OnSortChange(val sort: SortBy) : DetailPenilaianEvent()
    data class OnNotesToggle(val movementId: String) : DetailPenilaianEvent()
    data object OnBackPressed : DetailPenilaianEvent()
    data object OnRefresh : DetailPenilaianEvent()
}
