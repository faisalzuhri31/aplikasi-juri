package com.sarah.features.judge.sessionselection

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveMyScoresUseCase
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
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
                combine(
                    flowOf(competition.id),
                    _state.map { it.currentCabangId }
                ) { competitionId, cabangId ->
                    competitionId to cabangId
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
                _state.update { it.copy(session = session) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error observing session: ${e.message}")
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: SessionSelectionEvent) {
        when (event) {
            is SessionSelectionEvent.OnSessionClick -> {
                val currentState = _state.value
                _effect.trySend(
                    SessionSelectionEffect.NavigateToParticipantSelection(
                        isBrowsing = true,
                        groupId = currentState.currentGroupName,
                        roundId = event.sessionId,
                        cabangId = currentState.currentCabangId
                    )
                )
            }
            is SessionSelectionEvent.ShowError -> {
                viewModelScope.launch {
                    _effect.trySend(SessionSelectionEffect.ShowSnackbar(SnackbarData(event.message, SnackbarType.ERROR)))
                }
            }
        }
    }
}
