package com.sarah.features.judge.cabang

import com.sarah.domain.model.Cabang
import com.sarah.domain.model.Session

data class CabangSelectionUiState(
    val cabangList: List<Cabang> = emptyList(),
    val session: Session? = null,
    val activeCompetitionId: String? = null,
    val currentUserUid: String = "",
    val loadingCabangId: String? = null,
) {

    fun isReady(cabangId: String): Boolean {
        return session?.phaseSelections?.get(currentUserUid) == cabangId
    }

    fun getReadyCountFor(cabangId: String): Int {
        return session?.phaseSelections?.values?.count { it == cabangId } ?: 0
    }

    val readyCount: Int
        get() = session?.phaseSelections?.size ?: 0
}