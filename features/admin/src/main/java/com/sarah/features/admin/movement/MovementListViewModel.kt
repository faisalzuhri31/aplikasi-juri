package com.sarah.features.admin.movement

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.AddMovementUseCase
import com.sarah.domain.usecase.DeleteMovementUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveMovementsUseCase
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
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.CancellationException
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MovementListViewModel @Inject constructor(
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeMovements: ObserveMovementsUseCase,
    private val addMovement: AddMovementUseCase,
    private val deleteMovement: DeleteMovementUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val nav = savedStateHandle.toRoute<MovementListNavigation>()
    private val cabangId: String = nav.cabangId
    private val roundId: String = nav.roundId

    private val _state = MutableStateFlow(MovementListUiState(cabangId = cabangId, roundId = roundId))
    val state: StateFlow<MovementListUiState> = _state.asStateFlow()

    private val _effect = Channel<MovementListEffect>(Channel.BUFFERED)
    val effect get() = _effect.receiveAsFlow()

    init {
        observeActiveCompetition()
            .filterNotNull()
            .onEach { competition -> _state.update { it.copy(competitionId = competition.id) } }
            .flatMapLatest { competition -> observeMovements(competition.id, cabangId, roundId) }
            .distinctUntilChanged()
            .onEach { movements ->
                _state.update { it.copy(movementList = movements, isLoading = false) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                android.util.Log.e("FIRESTORE_SILENT", "Error observing movements: ${e.message}")
                _state.update { it.copy(isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: MovementListEvent) {
        when(event) {
            is MovementListEvent.OnNameChange -> onNameChange(event.name)
            is MovementListEvent.OnAddClick -> onAddClick()
            is MovementListEvent.OnDeleteClick -> onDeleteClick(event.movementId)
            is MovementListEvent.OnBackClick -> onBackClick()
            is MovementListEvent.OnMovementClick -> onMovementClick(event.movementId)
            is MovementListEvent.OnFabClick -> onFabClick()
        }
    }

    private fun onNameChange(value: String) {
        _state.update { it.copy(newName = value) }
    }

    private fun onBackClick() {
        _effect.trySend(MovementListEffect.NavigateBack)
    }

    private fun onDeleteClick(movementId: String) {
        val competitionId = _state.value.competitionId ?: return
        viewModelScope.launch {
            deleteMovement(competitionId, cabangId, roundId, movementId)
        }
    }

    private fun onMovementClick(movementId: String) {
        // Navigate to edit screen with movementId
        // This will be implemented in Navigation
        _effect.trySend(MovementListEffect.NavigateToEdit(movementId))
    }

    private fun onFabClick() {
        // Navigate to edit screen for new movement (empty movementId)
        _effect.trySend(MovementListEffect.NavigateToEdit(""))
    }

    private fun onAddClick() {
        val state = _state.value
        val competitionId = state.competitionId ?: return
        if (state.newName.isBlank() || state.isAdding) return

        _state.update { it.copy(isAdding = true) }

        viewModelScope.launch {
            val nextOrder = state.movementList.size + 1
            when(val result = addMovement(competitionId, cabangId, roundId, state.newName, nextOrder)) {
                is AppResult.Success -> {
                    _state.update { it.copy(isAdding = false, newName = "") }
                }
                is AppResult.Error -> {
                    val message = when(result) {
                        is AppResult.Error.Remote -> result.message
                        is AppResult.Error.Validation -> result.message
                    }

                    _state.update {
                        it.copy(isAdding = false)
                    }

                    _effect.trySend(
                        MovementListEffect.ShowSnackbar(
                            SnackbarData(
                                message = message,
                                type = SnackbarType.ERROR,
                            )
                        )
                    )
                }
            }
        }
    }
}