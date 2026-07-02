package com.sarah.features.coordinator.screen.attendance

import com.sarah.domain.model.Participant
import com.sarah.uikit.ui.component.SnackbarData

data class AttendanceUiState(
    val participants: List<Participant> = emptyList(),
    val selectedGroup: String? = null,
    val competitionId: String? = null,
    val isLoading: Boolean = false,
    val snackbar: SnackbarData? = null,
) {
    val groups: List<String>
        get() = participants.map { it.group }.distinct().sorted()

    val filteredParticipants: List<Participant>
        get() = if (selectedGroup == null) participants
        else participants.filter { it.group == selectedGroup }

    val presentCount: Int
        get() = participants.count { it.isPresent }

    val totalCount: Int
        get() = participants.size
}