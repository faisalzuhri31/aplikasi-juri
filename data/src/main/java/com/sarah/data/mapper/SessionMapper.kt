package com.sarah.data.mapper

import com.sarah.data.model.SessionDto
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.model.Session

fun SessionDto.toDomain(): Session = Session(
    currentMovementIndex = currentMovementIndex,
    currentMovementId    = currentMovementId,
    timerStartedAt       = timerStartedAt?.time ?: 0L,
    timerDurationSeconds = timerDurationSeconds,
    phase                = when (phase.lowercase()) {
        "participant_selection" -> SessionPhase.PARTICIPANT_SELECTION
        "scoring"               -> SessionPhase.SCORING
        else                    -> SessionPhase.GROUP_SELECTION
    },
    activeGroup          = activeGroup,
    readyJudges          = readyJudges,
    assignedJudges       = assignedJudges,
)