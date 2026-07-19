package com.sarah.features.judge.cabang

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveCabangUseCase
import com.sarah.domain.usecase.ObserveMyScoresUseCase
import com.sarah.domain.usecase.ObserveRoundsUseCase
import com.sarah.domain.usecase.ObserveSessionUseCase
import com.sarah.domain.usecase.SetCabangReadyUseCase
import com.sarah.features.judge.cabang.CabangSelectionEffect.ShowSnackbar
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
class CabangSelectionViewModel @Inject constructor(
    private val setCabangReady: SetCabangReadyUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val observeMyScores: ObserveMyScoresUseCase,
    private val observeRounds: ObserveRoundsUseCase,
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeCabang: ObserveCabangUseCase,
    observeSession: ObserveSessionUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(CabangSelectionUiState())
    val state: StateFlow<CabangSelectionUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<CabangSelectionEffect>(
        replay = 1, extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effect = _effect.asSharedFlow()

    init {
        val nav = savedStateHandle.toRoute<CabangSelectionNavigation>()
        _state.update { it.copy(isBrowsing = nav.isBrowsing, currentGroupName = nav.groupId.orEmpty()) }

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
            .onEach { competition -> _state.update { it.copy(activeCompetitionId = competition?.id) } }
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
                        }.launchIn(viewModelScope)
                }
            }
            .catch { }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeSession(competition.id) }
            .filterNotNull()
            .distinctUntilChanged()
            .onEach { session ->
                _state.update { it.copy(session = session) }
                if (!_state.value.isBrowsing && (session.phase == SessionPhase.SESSION_SELECTION ||
                    session.phase == SessionPhase.PARTICIPANT_SELECTION ||
                    session.phase == SessionPhase.SCORING)
                ) {
                    _effect.emit(CabangSelectionEffect.NavigateToSessionSelection(isBrowsing = false))
                }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: CabangSelectionEvent) {
        when (event) {
            is CabangSelectionEvent.OnReadyClick -> onReadyClick(event.cabangId)
            is CabangSelectionEvent.OnCabangClick -> {
                viewModelScope.launch {
                    val nav = savedStateHandle.toRoute<CabangSelectionNavigation>()
                    _effect.emit(CabangSelectionEffect.NavigateToSessionSelection(
                        isBrowsing = true,
                        groupId = nav.groupId,
                        cabangId = event.cabangId
                    ))
                }
            }
            is CabangSelectionEvent.ShowError -> {
                viewModelScope.launch {
                    _effect.emit(ShowSnackbar(SnackbarData(event.message, SnackbarType.ERROR)))
                }
            }
        }
    }

    private fun onReadyClick(cabangId: String) {
        val competitionId = _state.value.activeCompetitionId ?: return
        val judgeUid = _state.value.currentUserUid
        if (judgeUid.isBlank() || _state.value.isReady(cabangId)) return

        _state.update { it.copy(loadingCabangId = cabangId, isBrowsing = false) }

        viewModelScope.launch {
            when (val result = setCabangReady(competitionId, judgeUid, cabangId)) {
                is AppResult.Success -> {
                    _state.update { it.copy(loadingCabangId = null) }
                }
                is AppResult.Error.Remote -> {
                    _state.update { it.copy(loadingCabangId = null) }
                    _effect.emit(ShowSnackbar(SnackbarData(result.message, SnackbarType.ERROR)))
                }
                else -> _state.update { it.copy(loadingCabangId = null) }
            }
        }
    }
}