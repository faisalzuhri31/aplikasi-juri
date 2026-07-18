package com.sarah.data.mapper

import com.sarah.data.model.SessionDto
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.model.Session

fun SessionDto.toDomain(): Session = Session(
    currentMovementIndex = currentMovementIndex,
    currentMovementId = currentMovementId,
    phase = when (phase.lowercase()) {
        "session_selection" -> SessionPhase.SESSION_SELECTION
        "group_selection" -> SessionPhase.GROUP_SELECTION
        "participant_selection" -> SessionPhase.PARTICIPANT_SELECTION
        "scoring" -> SessionPhase.SCORING
        else -> SessionPhase.SESSION_SELECTION
    },
    activeJudgingSessionId = activeJudgingSessionId,
    activeGroup = activeGroup,
    phaseSelections = phaseSelections,
    completedJudgingSessionIds = completedJudgingSessionIds,
    completedGroupsInActiveSession = completedGroupsInActiveSession,
    readyJudges = readyJudges,
    assignedJudges = assignedJudges,
)