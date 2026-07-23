package com.sarah.features.admin.participant.list

sealed class ParticipantListEvent {
    data class OnGroupFilterSelect(val group: String?) : ParticipantListEvent()
    data class OnDeleteClick(val participantId: String) : ParticipantListEvent()
    object OnAddClick : ParticipantListEvent()
}