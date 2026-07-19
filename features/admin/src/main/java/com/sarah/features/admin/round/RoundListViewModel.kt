package com.sarah.features.admin.round

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.AddRoundUseCase
import com.sarah.domain.usecase.DeleteRoundUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveRoundsUseCase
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
class RoundListViewModel @Inject constructor(
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeRounds: ObserveRoundsUseCase,
    private val addRound: AddRoundUseCase,
    private val deleteRound: DeleteRoundUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val cabangId: String = savedStateHandle.toRoute<RoundListNavigation>().cabangId

    private val _state = MutableStateFlow(RoundListUiState(cabangId = cabangId))
    val state: StateFlow<RoundListUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<RoundListEffect>(
        replay = 0, extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val effect get() = _effect.asSharedFlow()

    init {
        observeActiveCompetition()
            .onEach { competition -> _state.update { it.copy(competitionId = competition?.id) } }
            .filterNotNull()
            .flatMapLatest { competition -> observeRounds(competition.id, cabangId) }
            .onEach { list -> _state.update { it.copy(rounds = list, isLoading = false) } }
            .catch { e ->
                _state.update { it.copy(isLoading = false) }
                _effect.emit(RoundListEffect.ShowSnackbar(SnackbarData(e.localizedMessage ?: "Error", SnackbarType.ERROR)))
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: RoundListEvent) {
        when (event) {
            is RoundListEvent.OnAddClick -> onAddClick()
            is RoundListEvent.OnDeleteClick -> onDeleteClick(event.roundId)
            is RoundListEvent.OnRoundClick -> onRoundClick(event.roundId)
            is RoundListEvent.OnNameChange -> onNameChange(event.name)
            RoundListEvent.OnBackClick -> viewModelScope.launch { _effect.emit(RoundListEffect.NavigateBack) }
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
            val order = _state.value.rounds.size + 1
            when (val result = addRound(competitionId, cabangId, name, order)) {
                is AppResult.Success -> _state.update { it.copy(isAdding = false, newName = "") }
                is AppResult.Error.Remote -> {
                    _state.update { it.copy(isAdding = false) }
                    _effect.emit(RoundListEffect.ShowSnackbar(SnackbarData(result.message, SnackbarType.ERROR)))
                }
                else -> _state.update { it.copy(isAdding = false) }
            }
        }
    }

    private fun onDeleteClick(roundId: String) {
        val competitionId = _state.value.competitionId ?: return
        viewModelScope.launch { deleteRound(competitionId, cabangId, roundId) }
    }

    private fun onRoundClick(roundId: String) {
        viewModelScope.launch {
            _effect.emit(RoundListEffect.NavigateToMovementList(cabangId, roundId))
        }
    }
}
