package com.sarah.features.judge.cabang

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveCabangUseCase
import com.sarah.domain.usecase.ObserveMyScoresUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import com.sarah.domain.usecase.ObserveRoundsUseCase
import com.sarah.domain.usecase.ObserveSessionUseCase
import com.sarah.domain.usecase.ResetScoringCounterUseCase
import com.sarah.features.judge.cabang.CabangSelectionEffect.ShowSnackbar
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
class CabangSelectionViewModel @Inject constructor(
    private val resetScoringCounter: ResetScoringCounterUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val observeMyScores: ObserveMyScoresUseCase,
    private val observeRounds: ObserveRoundsUseCase,
    observeCabang: ObserveCabangUseCase,
    observeSession: ObserveSessionUseCase,
    observeParticipants: ObserveParticipantsUseCase,
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(CabangSelectionUiState())
    val state: StateFlow<CabangSelectionUiState> = _state.asStateFlow()

    private val _effect = Channel<CabangSelectionEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        val nav = try {
            savedStateHandle.toRoute<CabangSelectionNavigation>()
        } catch (e: Exception) {
            CabangSelectionNavigation()
        }
        _state.update { it.copy(currentGroupName = nav.groupId.orEmpty(), isBrowsing = nav.isBrowsing) }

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
            .flatMapLatest { competition -> observeCabang(competition.id).map { competition.id to it } }
            .distinctUntilChanged()
            .onEach { (competitionId, cabangList) ->
                _state.update { it.copy(cabangList = cabangList) }
                cabangList.forEach { cabang ->
                    observeRounds(competitionId, cabang.id)
                        .onEach { rounds ->
                            _state.update { state ->
                                val newMap = state.cabangToRounds.toMutableMap()
                                newMap[cabang.id] = rounds.map { it.id }
                                state.copy(cabangToRounds = newMap)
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
                _state.update { it.copy(session = session) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error observing session: ${e.message}")
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: CabangSelectionEvent) {
        when (event) {
            is CabangSelectionEvent.OnCabangClick -> {
                viewModelScope.launch {
                    val currentState = _state.value
                    _effect.trySend(CabangSelectionEffect.NavigateToSessionSelection(
                        isBrowsing = true,
                        groupId = currentState.currentGroupName,
                        cabangId = event.cabangId
                    ))
                }
            }
            is CabangSelectionEvent.ShowError -> {
                viewModelScope.launch {
                    _effect.trySend(ShowSnackbar(SnackbarData(event.message, SnackbarType.ERROR)))
                }
            }
        }
    }
}
