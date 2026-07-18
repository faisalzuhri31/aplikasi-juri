package com.sarah.features.admin.judgingsession

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.AddJudgingSessionUseCase
import com.sarah.domain.usecase.DeleteJudgingSessionUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveJudgingSessionsUseCase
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
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class JudgingSessionListViewModel @Inject constructor(
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeJudgingSessions: ObserveJudgingSessionsUseCase,
    private val addJudgingSession: AddJudgingSessionUseCase,
    private val deleteJudgingSession: DeleteJudgingSessionUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(JudgingSessionListUiState())
    val state: StateFlow<JudgingSessionListUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<JudgingSessionListEffect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val effect get() = _effect.asSharedFlow()

    init {
        observeActiveCompetition()
            .onEach { competition ->
                _state.update { it.copy(competitionId = competition?.id) }
            }
            .filterNotNull()
            .flatMapLatest { competition ->
                observeJudgingSessions(competition.id)
            }
            .onEach { sessions ->
                _state.update { it.copy(sessions = sessions, isLoading = false) }
            }
            .catch { e ->
                _state.update { it.copy(isLoading = false) }
                _effect.emit(JudgingSessionListEffect.ShowSnackbar(SnackbarData(e.localizedMessage ?: "Error", SnackbarType.ERROR)))
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: JudgingSessionListEvent) {
        when (event) {
            is JudgingSessionListEvent.OnAddClick -> onAddClick()
            is JudgingSessionListEvent.OnDeleteClick -> onDeleteClick(event.sessionId)
            is JudgingSessionListEvent.OnSessionClick -> onSessionClick(event.sessionId)
            is JudgingSessionListEvent.OnNameChange -> onNameChange(event.name)
            JudgingSessionListEvent.OnBackClick -> viewModelScope.launch { _effect.emit(JudgingSessionListEffect.NavigateBack) }
        }
    }

    private fun onNameChange(name: String) {
        _state.update { it.copy(newName = name) }
    }

    private fun onAddClick() {
        val competitionId = _state.value.competitionId ?: return
        val name = _state.value.newName
        if (name.isBlank() || _state.value.isAdding) return

        _state.update { it.copy(isAdding = true) }
        viewModelScope.launch {
            val order = _state.value.sessions.size + 1
            when (val result = addJudgingSession(competitionId, name, order)) {
                is AppResult.Success -> {
                    _state.update { it.copy(isAdding = false, newName = "") }
                }
                is AppResult.Error.Remote -> {
                    _state.update { it.copy(isAdding = false) }
                    _effect.emit(JudgingSessionListEffect.ShowSnackbar(SnackbarData(result.message, SnackbarType.ERROR)))
                }
                else -> _state.update { it.copy(isAdding = false) }
            }
        }
    }

    private fun onDeleteClick(sessionId: String) {
        val competitionId = _state.value.competitionId ?: return
        viewModelScope.launch {
            deleteJudgingSession(competitionId, sessionId)
        }
    }

    private fun onSessionClick(sessionId: String) {
        viewModelScope.launch {
            _effect.emit(JudgingSessionListEffect.NavigateToMovementList(sessionId))
        }
    }
}
