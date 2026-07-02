package com.sarah.features.admin.participant.list

sealed class ParticipantListEvent {
    data class OnGroupFilterSelect(val group: String?) : ParticipantListEvent()
    object OnAddClick : ParticipantListEvent()
}