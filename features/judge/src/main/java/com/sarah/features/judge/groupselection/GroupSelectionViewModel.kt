package com.sarah.features.judge.groupselection

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveCabangUseCase
import com.sarah.domain.usecase.ObserveMyScoresUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import com.sarah.domain.usecase.ObserveRoundsUseCase
import com.sarah.domain.usecase.ObserveSessionUseCase
import com.sarah.domain.usecase.ResetScoringCounterUseCase
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.CancellationException
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class GroupSelectionViewModel @Inject constructor(
    private val resetScoringCounter: ResetScoringCounterUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val observeMyScores: ObserveMyScoresUseCase,
    private val observeCabang: ObserveCabangUseCase,
    private val observeRounds: ObserveRoundsUseCase,
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    private val observeParticipants: ObserveParticipantsUseCase,
    observeSession: ObserveSessionUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(GroupSelectionUiState())
    val state: StateFlow<GroupSelectionUiState> = _state.asStateFlow()

    private val _effect = Channel<GroupSelectionEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        val nav = try {
            savedStateHandle.toRoute<GroupSelectionNavigation>()
        } catch (e: Exception) {
            GroupSelectionNavigation()
        }
        _state.update { it.copy(isBrowsing = nav.isBrowsing) }

        viewModelScope.launch {
            val user = getCurrentUser()
            val uid = user?.uid ?: ""
            _state.update { it.copy(currentUserUid = uid) }

            if (uid.isNotBlank()) {
                observeMyScores(uid)
                    .onEach { scores ->
                        val map = scores.groupBy { it.groupId }
                            .mapValues { entry -> entry.value.map { it.sessionId } }
                        _state.update { it.copy(mySubmittedRoundsByGroup = map) }
                    }
                    .catch { e ->
                        if (e is CancellationException) throw e
                        Log.e("FIRESTORE_SILENT", "Error observing scores: ${e.message}")
                    }
                    .launchIn(viewModelScope)
            }
        }

        observeActiveCompetition()
            .onEach { competition ->
                val compId = competition?.id
                _state.update { it.copy(activeCompetitionId = compId) }
                compId?.let { id ->
                    viewModelScope.launch { resetScoringCounter(id) }
                }
            }
            .filterNotNull()
            .flatMapLatest { competition ->
                observeParticipants(competition.id)
            }
            .distinctUntilChanged()
            .onEach { participants ->
                val groups = participants
                    .map { it.group.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .sorted()
                _state.update { it.copy(groups = groups) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error observing participants: ${e.message}")
            }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition ->
                observeCabang(competition.id).map { competition.id to it }
            }
            .onEach { (competitionId, cabangList) ->
                cabangList.forEach { cabang ->
                    observeRounds(competitionId, cabang.id)
                        .onEach { rounds ->
                            _state.update { state ->
                                val newAllRoundIds = (state.allRoundIds + rounds.map { it.id }).distinct()
                                state.copy(allRoundIds = newAllRoundIds)
                            }
                        }
                        .catch { e ->
                            if (e is CancellationException) throw e
                            Log.e("FIRESTORE_SILENT", "Error observing rounds: ${e.message}")
                        }
                        .launchIn(viewModelScope)
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error in cabang flow: ${e.message}")
            }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeSession(competition.id) }
            .filterNotNull()
            .distinctUntilChanged()
            .onEach { session ->
                val currentState = _state.value
                _state.update { it.copy(session = session) }

                if (session.activeGroup.isBlank()) return@onEach

                val hasSubmittedActiveRound = currentState.mySubmittedRoundsByGroup[session.activeGroup]
                    ?.contains(session.activeJudgingSessionId) == true

                val isPhaseForward = session.phase == SessionPhase.SESSION_SELECTION || 
                                     session.phase == SessionPhase.CABANG_SELECTION ||
                                     session.phase == SessionPhase.PARTICIPANT_SELECTION

                val shouldAutoJump = isPhaseForward || (session.phase == SessionPhase.SCORING && !hasSubmittedActiveRound)

                if (shouldAutoJump) {
                    _state.update { it.copy(isBrowsing = false) }

                    when (session.phase) {
                        SessionPhase.SESSION_SELECTION -> {
                            _effect.trySend(GroupSelectionEffect.NavigateToSessionSelection(groupId = session.activeGroup))
                        }
                        SessionPhase.CABANG_SELECTION -> {
                            _effect.trySend(GroupSelectionEffect.NavigateToCabangSelection(groupId = session.activeGroup))
                        }
                        SessionPhase.PARTICIPANT_SELECTION -> {
                            _effect.trySend(GroupSelectionEffect.NavigateToParticipantSelection(
                                groupId = session.activeGroup,
                                roundId = session.activeJudgingSessionId,
                                cabangId = session.activeCabangId
                            ))
                        }
                        SessionPhase.SCORING -> {
                            val myParticipantId = session.assignedJudges[currentState.currentUserUid]
                            if (myParticipantId != null) {
                                _effect.trySend(GroupSelectionEffect.NavigateToScoring(
                                    participantId = myParticipantId,
                                    roundId = session.activeJudgingSessionId,
                                    cabangId = session.activeCabangId,
                                    groupId = session.activeGroup
                                ))
                            }
                        }
                        else -> { }
                    }
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error observing session: ${e.message}")
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: GroupSelectionEvent) {
        when (event) {
            is GroupSelectionEvent.OnGroupClick -> onGroupClick(event.groupId)
            is GroupSelectionEvent.ShowError -> {
                viewModelScope.launch {
                    _effect.trySend(GroupSelectionEffect.ShowSnackbar(SnackbarData(event.message, SnackbarType.ERROR)))
                }
            }
        }
    }

    private fun onGroupClick(groupId: String) {
        _effect.trySend(GroupSelectionEffect.NavigateToCabangSelection(groupId = groupId))
    }
}
