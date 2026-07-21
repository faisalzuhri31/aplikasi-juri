package com.sarah.features.judge.sessionselection

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveMyScoresUseCase
import com.sarah.domain.usecase.ObserveRoundsUseCase
import com.sarah.domain.usecase.ObserveSessionUseCase
import com.sarah.domain.usecase.ResetScoringCounterUseCase
import com.sarah.domain.usecase.SetSessionReadyUseCase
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
import kotlinx.coroutines.flow.filter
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
class SessionSelectionViewModel @Inject constructor(
    private val setSessionReady: SetSessionReadyUseCase,
    private val resetScoringCounter: ResetScoringCounterUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val observeMyScores: ObserveMyScoresUseCase,
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeRounds: ObserveRoundsUseCase,
    observeSession: ObserveSessionUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(SessionSelectionUiState())
    val state: StateFlow<SessionSelectionUiState> = _state.asStateFlow()

    private val _effect = Channel<SessionSelectionEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        val nav = try {
            savedStateHandle.toRoute<SessionSelectionNavigation>()
        } catch (e: Exception) {
            SessionSelectionNavigation()
        }
        _state.update { 
            it.copy(
                isBrowsing = nav.isBrowsing,
                currentGroupName = nav.groupId.orEmpty(),
                currentCabangId = nav.cabangId.orEmpty()
            ) 
        }

        viewModelScope.launch {
            val user = getCurrentUser()
            val uid = user?.uid ?: ""
            _state.update { it.copy(currentUserUid = uid) }
            
            if (uid.isNotBlank()) {
                observeMyScores(uid)
                    .onEach { scores -> 
                        val activeGroupId = _state.value.currentGroupName
                        val filteredScores = if (activeGroupId.isNotBlank()) {
                            scores.filter { it.groupId == activeGroupId }
                        } else {
                            emptyList()
                        }
                        _state.update { it.copy(mySubmittedSessions = filteredScores.map { s -> s.sessionId }) }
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
                _state.update { it.copy(activeCompetitionId = competition?.id) }
                competition?.id?.let { id ->
                    viewModelScope.launch { resetScoringCounter(id) }
                }
            }
            .filterNotNull()
            .flatMapLatest { competition ->
                observeSession(competition.id).filterNotNull()
                    .map { session ->
                        competition.id to session.activeCabangId
                    }
            }
            .distinctUntilChanged()
            .filter { (_, cabangId) -> cabangId.isNotBlank() }
            .flatMapLatest { (competitionId, cabangId) ->
                observeRounds(competitionId, cabangId)
            }
            .distinctUntilChanged()
            .onEach { rounds ->
                _state.update { it.copy(sessions = rounds) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error observing rounds: ${e.message}")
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

                if (!currentState.isBrowsing && session.phase == SessionPhase.PARTICIPANT_SELECTION) {
                    Log.d("NAV_SYNC", "Kuorum Sesi tercapai: NavigateToParticipantSelection")
                    _effect.trySend(
                        SessionSelectionEffect.NavigateToParticipantSelection(
                            isBrowsing = false,
                            groupId = session.activeGroup,
                            roundId = session.activeJudgingSessionId
                        )
                    )
                }

            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error observing session: ${e.message}")
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: SessionSelectionEvent) {
        when (event) {
            is SessionSelectionEvent.OnReadyClick -> onReadyClick(event.sessionId)
            is SessionSelectionEvent.ShowError -> {
                viewModelScope.launch {
                    _effect.trySend(SessionSelectionEffect.ShowSnackbar(SnackbarData(event.message, SnackbarType.ERROR)))
                }
            }
        }
    }

    private fun onReadyClick(sessionId: String) {
        val competitionId = _state.value.activeCompetitionId ?: return
        val judgeUid = _state.value.currentUserUid
        if (judgeUid.isBlank() || _state.value.isReady(sessionId)) return

        _state.update { it.copy(loadingSessionId = sessionId, isBrowsing = false) }

        viewModelScope.launch {
            when (val result = setSessionReady(competitionId, judgeUid, sessionId)) {
                is AppResult.Success -> {
                    _state.update { it.copy(loadingSessionId = null) }
                }
                is AppResult.Error.Remote -> {
                    _state.update { it.copy(loadingSessionId = null) }
                    _effect.trySend(SessionSelectionEffect.ShowSnackbar(SnackbarData(result.message, SnackbarType.ERROR)))
                }
                else -> _state.update { it.copy(loadingSessionId = null) }
            }
        }
    }
}
