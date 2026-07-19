package com.sarah.features.judge.sessionselection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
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
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeRounds: ObserveRoundsUseCase,
    observeSession: ObserveSessionUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SessionSelectionUiState())
    val state: StateFlow<SessionSelectionUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<SessionSelectionEffect>(
        replay = 0, extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effect get() = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            val user = getCurrentUser()
            _state.update { it.copy(currentUserUid = user?.uid ?: "") }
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
                if (session.phase == SessionPhase.PARTICIPANT_SELECTION ||
                    session.phase == SessionPhase.SCORING
                ) {
                    _effect.emit(SessionSelectionEffect.NavigateToGroupSelection)
                }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: SessionSelectionEvent) {
        when (event) {
            is SessionSelectionEvent.OnReadyClick -> onReadyClick(event.sessionId)
        }
    }

    private fun onReadyClick(sessionId: String) {
        val competitionId = _state.value.activeCompetitionId ?: return
        val judgeUid = _state.value.currentUserUid
        if (judgeUid.isBlank() || _state.value.isReady(sessionId)) return

        _state.update { it.copy(loadingSessionId = sessionId) }

        viewModelScope.launch {
            when (val result = setSessionReady(competitionId, judgeUid, sessionId)) {
                is AppResult.Success -> _state.update { it.copy(loadingSessionId = null) }
                is AppResult.Error.Remote -> {
                    _state.update { it.copy(loadingSessionId = null) }
                    _effect.emit(SessionSelectionEffect.ShowSnackbar(SnackbarData(result.message, SnackbarType.ERROR)))
                }
                else -> _state.update { it.copy(loadingSessionId = null) }
            }
        }
    }
}