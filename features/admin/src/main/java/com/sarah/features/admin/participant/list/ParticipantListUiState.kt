package com.sarah.features.admin.participant.list

import com.sarah.domain.model.Participant
import com.sarah.uikit.ui.component.SnackbarData

data class ParticipantListUiState(
    val participants: List<Participant> = emptyList(),
    val selectedGroup: String? = null,
    val competitionId: String? = null,
    val isLoading: Boolean = false,
) {
    val groups: List<String>
        get() = participants.map { it.group.trim() }.filter { it.isNotBlank() }.distinct().sorted()

    val filteredParticipants: List<Participant>
        get() = if (selectedGroup == null) participants
        else participants.filter { it.group.trim().equals(selectedGroup.trim(), ignoreCase = true) }
}