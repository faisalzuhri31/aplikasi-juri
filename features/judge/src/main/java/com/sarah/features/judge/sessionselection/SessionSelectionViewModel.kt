package com.sarah.features.judge.sessionselection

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
import com.sarah.domain.usecase.SetSessionReadyUseCase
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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SessionSelectionViewModel @Inject constructor(
    private val setSessionReady: SetSessionReadyUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val observeMyScores: ObserveMyScoresUseCase,
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeRounds: ObserveRoundsUseCase,
    observeSession: ObserveSessionUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(SessionSelectionUiState())
    val state: StateFlow<SessionSelectionUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<SessionSelectionEffect>(
        replay = 1, extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effect = _effect.asSharedFlow()

    init {
        val nav = savedStateHandle.toRoute<SessionSelectionNavigation>()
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
                        val filteredScores = if (nav.isBrowsing && nav.groupId != null) {
                            scores.filter { it.groupId == nav.groupId }
                        } else {
                            scores
                        }
                        _state.update { it.copy(mySubmittedSessions = filteredScores.map { s -> s.sessionId }) }
                    }
                    .launchIn(viewModelScope)
            }
        }

        observeActiveCompetition()
            .onEach { competition ->
                android.util.Log.d("ObserveRounds", "competitionId observed: ${competition?.id}")
                _state.update { it.copy(activeCompetitionId = competition?.id) }
            }
            .filterNotNull()
            .flatMapLatest { competition ->
                observeSession(competition.id).filterNotNull()
                    .map { session ->
                        android.util.Log.d("ObserveRounds", "activeCabangId observed: ${session.activeCabangId}")
                        competition.id to session.activeCabangId
                    }
            }
            .distinctUntilChanged()
            .filter { (_, cabangId) -> cabangId.isNotBlank() }
            .flatMapLatest { (competitionId, cabangId) ->
                android.util.Log.d("ObserveRounds", "calling observeRounds for: $competitionId / $cabangId")
                observeRounds(competitionId, cabangId)
            }
            .distinctUntilChanged()
            .onEach { rounds ->
                android.util.Log.d("ObserveRounds", "rounds emitted to ViewModel: ${rounds.size}")
                _state.update { it.copy(sessions = rounds) }
            }
            .catch { e ->
                android.util.Log.e("ObserveRounds", "ViewModel error", e)
            }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeSession(competition.id) }
            .filterNotNull()
            .distinctUntilChanged()
            .onEach { session ->
                _state.update { it.copy(session = session) }
                if (!_state.value.isBrowsing && (session.phase == SessionPhase.PARTICIPANT_SELECTION ||
                    session.phase == SessionPhase.SCORING)
                ) {
                    _effect.emit(SessionSelectionEffect.NavigateToParticipantSelection(isBrowsing = false))
                }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: SessionSelectionEvent) {
        when (event) {
            is SessionSelectionEvent.OnReadyClick -> onReadyClick(event.sessionId)
            is SessionSelectionEvent.OnSessionClick -> {
                viewModelScope.launch {
                    val nav = savedStateHandle.toRoute<SessionSelectionNavigation>()
                    _effect.emit(SessionSelectionEffect.NavigateToParticipantSelection(
                        groupId = nav.groupId,
                        roundId = event.sessionId
                    ))
                }
            }
            is SessionSelectionEvent.ShowError -> {
                viewModelScope.launch {
                    _effect.emit(SessionSelectionEffect.ShowSnackbar(SnackbarData(event.message, SnackbarType.ERROR)))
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
                    _effect.emit(SessionSelectionEffect.ShowSnackbar(SnackbarData(result.message, SnackbarType.ERROR)))
                }
                else -> _state.update { it.copy(loadingSessionId = null) }
            }
        }
    }
}