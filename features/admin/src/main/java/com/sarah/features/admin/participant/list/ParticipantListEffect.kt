package com.sarah.features.admin.participant.list

sealed class ParticipantListEffect {
    object NavigateToCreate : ParticipantListEffect()
}