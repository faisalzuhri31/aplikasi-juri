package com.sarah.data.mapper

import com.sarah.data.model.SessionDto
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.model.Session

fun SessionDto.toDomain(): Session = Session(
    phase = when (phase.lowercase()) {
        "group_selection" -> SessionPhase.GROUP_SELECTION
        "cabang_selection" -> SessionPhase.CABANG_SELECTION
        "session_selection" -> SessionPhase.SESSION_SELECTION
        "participant_selection" -> SessionPhase.PARTICIPANT_SELECTION
        "scoring" -> SessionPhase.SCORING
        else -> SessionPhase.GROUP_SELECTION
    },
    activeGroup = activeGroup,
    activeCabangId = activeCabangId,
    activeJudgingSessionId = activeJudgingSessionId,
    phaseSelections = phaseSelections,
    assignedJudges = assignedJudges,
    readyJudges = readyJudges,
    currentMovementIndex = currentMovementIndex,
    currentMovementId = currentMovementId,
    completedGroups = completedGroups,
    completedCabangByGroup = completedCabangByGroup,
    completedRoundsByCabangGroup = completedRoundsByCabangGroup,
    scoredJudgesCountPerMovement = scoredJudgesCountPerMovement,
)