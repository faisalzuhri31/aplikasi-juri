package com.sarah.features.admin.participant.form

sealed class ParticipantFormEvent {
    data class OnNameChange(val name: String) : ParticipantFormEvent()
    data class OnGroupChange(val group: String) : ParticipantFormEvent()
    data class OnOrderChange(val order: String) : ParticipantFormEvent()
    data object OnNavigateBack : ParticipantFormEvent()
    data object OnSaveClick : ParticipantFormEvent()
}