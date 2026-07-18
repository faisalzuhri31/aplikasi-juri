package com.sarah.features.judge.participantselection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.ClaimParticipantUseCase
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import com.sarah.domain.usecase.ObserveSessionUseCase
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ParticipantSelectionViewModel @Inject constructor(
    private val claimParticipant: ClaimParticipantUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    private val observeParticipants: ObserveParticipantsUseCase,
    private val observeSession: ObserveSessionUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ParticipantSelectionUiState())
    val state: StateFlow<ParticipantSelectionUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<ParticipantSelectionEffect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effect get() = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            val user = getCurrentUser()
            _state.update { it.copy(currentUserUid = user?.uid ?: "") }
        }

        observeActiveCompetition()
            .onEach { competition ->
                val compId = competition?.id
                _state.update { it.copy(activeCompetitionId = compId) }
            }
            .filterNotNull()
            .onEach { competition ->
                val competitionId = competition.id

                combine(
                    observeParticipants(competitionId),
                    observeSession(competitionId).filterNotNull()
                ) { participants, session ->
                    _state.update { it.copy(session = session) }

                    if (session.phase == SessionPhase.SCORING) {
                        val myParticipantId = session.assignedJudges[_state.value.currentUserUid]
                        if (myParticipantId != null) {
                            _effect.emit(ParticipantSelectionEffect.NavigateToScoring(myParticipantId))
                        }
                    }

                    if (session.phase == SessionPhase.GROUP_SELECTION ||
                        session.phase == SessionPhase.SESSION_SELECTION
                    ) {
                        _effect.emit(ParticipantSelectionEffect.NavigateBack)
                    }

                    val activeGroup = session.activeGroup
                    val filtered = if (activeGroup.isBlank()) {
                        participants
                    } else {
                        participants.filter { it.group.trim().equals(activeGroup.trim(), ignoreCase = true) }
                    }
                    _state.update { it.copy(participants = filtered) }
                }.launchIn(viewModelScope)
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: ParticipantSelectionEvent) {
        when (event) {
            is ParticipantSelectionEvent.OnNavigateToScoring -> onParticipantClick(event.participantId)
        }
    }

    private fun onParticipantClick(participantId: String) {
        val competitionId = _state.value.activeCompetitionId ?: return
        val judgeUid = _state.value.currentUserUid
        val state = _state.value

        if (state.myParticipantId == participantId) return
        if (participantId in state.claimedParticipantIds) return

        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            when (val result = claimParticipant(competitionId, judgeUid, participantId)) {
                is AppResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                }

                is AppResult.Error.Remote -> {
                    _state.update {
                        it.copy(isLoading = false)
                    }

                    _effect.emit(
                        ParticipantSelectionEffect.ShowSnackbar(
                            SnackbarData(
                                message = result.message,
                                type = SnackbarType.ERROR
                            )
                        )
                    )
                }

                else -> _state.update { it.copy(isLoading = false) }
            }
        }
    }
}