package com.sarah.features.judge.participantselection

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.ClaimParticipantUseCase
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveMyScoresUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import com.sarah.domain.usecase.ObserveSessionUseCase
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.CancellationException
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ParticipantSelectionViewModel @Inject constructor(
    private val claimParticipant: ClaimParticipantUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val observeMyScores: ObserveMyScoresUseCase,
    private val observeJudges: com.sarah.domain.usecase.ObserveJudgesUseCase,
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    private val observeParticipants: ObserveParticipantsUseCase,
    private val observeSession: ObserveSessionUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(ParticipantSelectionUiState())
    val state: StateFlow<ParticipantSelectionUiState> = _state.asStateFlow()

    private val _effect = Channel<ParticipantSelectionEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private val nav = try {
        savedStateHandle.toRoute<ParticipantSelectionNavigation>()
    } catch (e: Exception) {
        ParticipantSelectionNavigation()
    }
    private val navRoundId = nav.roundId
    private val navCabangId = nav.cabangId
    private val navGroupId = nav.groupId

    init {
        _state.update { it.copy(isBrowsing = nav.isBrowsing) }

        viewModelScope.launch {
            val user = getCurrentUser()
            val uid = user?.uid ?: ""
            _state.update { it.copy(currentUserUid = uid) }

            if (uid.isNotBlank()) {
                observeMyScores(uid)
                    .onEach { scores ->
                        val submittedParticipantIds = if (nav.roundId != null) {
                            scores.filter { it.sessionId == nav.roundId }.map { it.participantId }.toSet()
                        } else {
                            emptySet()
                        }
                        _state.update { it.copy(mySubmittedParticipantIds = submittedParticipantIds) }
                    }
                    .catch { e ->
                        if (e is CancellationException) throw e
                        android.util.Log.e("FIRESTORE_SILENT", "Error observing scores: ${e.message}")
                    }
                    .launchIn(viewModelScope)

                observeJudges()
                    .onEach { judges ->
                        _state.update { it.copy(judgeNameMapping = judges.associate { j -> j.uid to j.displayName }) }
                    }
                    .catch { e ->
                        if (e is CancellationException) throw e
                        android.util.Log.e("FIRESTORE_SILENT", "Error observing judges: ${e.message}")
                    }
                    .launchIn(viewModelScope)
            }
        }

        observeActiveCompetition()
            .onEach { competition ->
                _state.update { it.copy(activeCompetitionId = competition?.id) }
            }
            .filterNotNull()
            .onEach { competition ->
                val competitionId = competition.id

                combine(
                    observeParticipants(competitionId),
                    observeSession(competitionId).filterNotNull()
                ) { participants, session ->
                    val currentState = _state.value
                    _state.update { it.copy(session = session) }

                    // LOGIKA SINKRONISASI NAVIGASI
                    if (!currentState.isBrowsing && session.phase == SessionPhase.SCORING) {
                        val myParticipantId = session.assignedJudges[currentState.currentUserUid]
                        if (myParticipantId != null) {
                            _effect.trySend(
                                ParticipantSelectionEffect.NavigateToScoring(
                                    participantId = myParticipantId,
                                    roundId = navRoundId ?: session.activeJudgingSessionId,
                                    cabangId = navCabangId ?: session.activeCabangId,
                                    groupId = navGroupId ?: session.activeGroup
                                )
                            )
                        }
                    }

                    val activeGroup = nav.groupId ?: session.activeGroup
                    val filtered = if (activeGroup.isBlank()) {
                        participants
                    } else {
                        participants.filter { it.group.trim().equals(activeGroup.trim(), ignoreCase = true) }
                    }
                    _state.update { it.copy(participants = filtered) }
                }.onEach {
                    // No-op
                }.catch { e ->
                    if (e is CancellationException) throw e
                    android.util.Log.e("FIRESTORE_SILENT", "Error in combined flow: ${e.message}")
                }.launchIn(viewModelScope)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                android.util.Log.e("FIRESTORE_SILENT", "Error observing competition: ${e.message}")
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: ParticipantSelectionEvent) {
        when (event) {
            is ParticipantSelectionEvent.OnNavigateToScoring -> onParticipantClick(event.participantId)
            is ParticipantSelectionEvent.ShowError -> {
                viewModelScope.launch {
                    _effect.trySend(
                        ParticipantSelectionEffect.ShowSnackbar(
                            SnackbarData(
                                message = event.message,
                                type = SnackbarType.ERROR
                            )
                        )
                    )
                }
            }
        }
    }

    private fun onParticipantClick(participantId: String) {
        val competitionId = _state.value.activeCompetitionId ?: return
        val judgeUid = _state.value.currentUserUid
        val state = _state.value

        Log.d("NAV_LOG Participant", "onParticipantClick 1: ${state.getCurrentUserSelectedParticipant(judgeUid) == participantId}")
        Log.d("NAV_LOG Participant", "onParticipantClick 2: ${state.isParticipantTakenByOther(participantId, judgeUid)}")
        if (state.getCurrentUserSelectedParticipant(judgeUid) == participantId) {
            viewModelScope.launch {
                val session = state.session ?: return@launch
                _effect.trySend(
                    ParticipantSelectionEffect.NavigateToScoring(
                        participantId = participantId,
                        roundId = navRoundId ?: session.activeJudgingSessionId,
                        cabangId = navCabangId ?: session.activeCabangId,
                        groupId = navGroupId ?: session.activeGroup
                    )
                )
            }
            return
        }

        if (state.isParticipantTakenByOther(participantId, judgeUid)) return

        _state.update { it.copy(loadingParticipantId = participantId) }

        viewModelScope.launch {
            when (val result = claimParticipant(competitionId, judgeUid, participantId)) {
                is AppResult.Success -> {
                    _state.update { it.copy(loadingParticipantId = null) }
                    
                    val session = _state.value.session ?: return@launch
                    _effect.trySend(
                        ParticipantSelectionEffect.NavigateToScoring(
                            participantId = participantId,
                            roundId = navRoundId ?: session.activeJudgingSessionId,
                            cabangId = navCabangId ?: session.activeCabangId,
                            groupId = navGroupId ?: session.activeGroup
                        )
                    )
                }

                is AppResult.Error.Remote -> {
                    _state.update { it.copy(loadingParticipantId = null) }
                    _effect.trySend(
                        ParticipantSelectionEffect.ShowSnackbar(
                            SnackbarData(
                                message = result.message,
                                type = SnackbarType.ERROR
                            )
                        )
                    )
                }

                else -> _state.update { it.copy(loadingParticipantId = null) }
            }
        }
    }
}
