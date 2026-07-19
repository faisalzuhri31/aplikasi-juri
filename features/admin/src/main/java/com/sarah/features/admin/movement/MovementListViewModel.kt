package com.sarah.features.admin.movement

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.AddMovementUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveMovementsUseCase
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
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MovementListViewModel @Inject constructor(
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeMovements: ObserveMovementsUseCase,
    private val addMovement: AddMovementUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val nav = savedStateHandle.toRoute<MovementListNavigation>()
    private val cabangId: String = nav.cabangId
    private val roundId: String = nav.roundId

    private val _state = MutableStateFlow(MovementListUiState())
    val state: StateFlow<MovementListUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<MovementListEffect>(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effect get() = _effect.asSharedFlow()

    init {
        observeActiveCompetition()
            .filterNotNull()
            .onEach { competition -> _state.update { it.copy(competitionId = competition.id) } }
            .flatMapLatest { competition -> observeMovements(competition.id, cabangId, roundId) }
            .distinctUntilChanged()
            .onEach { movements ->
                _state.update { it.copy(movements = movements, isLoading = false) }
            }
            .catch { e ->
                _state.update {
                    it.copy(isLoading = false)
                }
                _effect.emit(
                    MovementListEffect.ShowSnackbar(
                        SnackbarData(
                            message = e.localizedMessage ?: "Gagal memuat gerakan",
                            type = SnackbarType.ERROR,
                        )
                    )
                )
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: MovementListEvent) {
        when(event) {
            is MovementListEvent.OnNewMovementNameChange -> onNewMovementNameChange(event.value)
            is MovementListEvent.OnAddMovement -> onAddMovement()
            is MovementListEvent.OnNavigateBack -> onNavigateBack()
        }
    }

    fun onNewMovementNameChange(value: String) {
        _state.update { it.copy(newMovementName = value) }
    }

    fun onNavigateBack() = viewModelScope.launch {
        _effect.emit(MovementListEffect.NavigateBack)
    }

    fun onAddMovement() {
        val state = _state.value
        val competitionId = state.competitionId ?: return
        if (state.newMovementName.isBlank() || state.isAdding) return

        _state.update { it.copy(isAdding = true) }

        viewModelScope.launch {
            val nextOrder = state.movements.size + 1
            when(val result = addMovement(competitionId, cabangId, roundId, state.newMovementName, nextOrder)) {
                is AppResult.Success -> {
                    _state.update { it.copy(isAdding = false, newMovementName = "") }
                }
                is AppResult.Error -> {
                    val message = when(result) {
                        is AppResult.Error.Remote -> result.message
                        is AppResult.Error.Validation -> result.message
                    }

                    _state.update {
                        it.copy(isAdding = false)
                    }

                    _effect.emit(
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