package com.sarah.features.admin.participant.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.AddParticipantUseCase
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ParticipantFormViewModel @Inject constructor(
    private val addParticipant: AddParticipantUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(ParticipantFormUiState())
    val state: StateFlow<ParticipantFormUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<ParticipantFormEffect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effect get() = _effect.asSharedFlow()

    private val competitionId: String = savedStateHandle
        .toRoute<ParticipantFormNavigation>()
        .competitionId
        .orEmpty()

    fun onEvent(event: ParticipantFormEvent) {
        when(event){
            is ParticipantFormEvent.OnNameChange -> onNameChange(value = event.name)
            is ParticipantFormEvent.OnGroupChange -> onGroupChange(value = event.group)
            is ParticipantFormEvent.OnOrderChange -> onOrderChange(value = event.order)
            is ParticipantFormEvent.OnSaveClick -> onSaveClick()
            is ParticipantFormEvent.OnNavigateBack -> onNavigateBack()
        }
    }

    fun onNameChange(value: String) {
        _state.update { it.copy(name = value, nameError = null) }
    }

    fun onGroupChange(value: String) {
        _state.update { it.copy(group = value, groupError = null) }
    }

    fun onOrderChange(value: String) {
        if (value.isEmpty() || value.toIntOrNull() != null) {
            _state.update { it.copy(order = value) }
        }
    }

    fun onNavigateBack() = viewModelScope.launch {
        _effect.emit(ParticipantFormEffect.NavigateBack)
    }

    fun onSaveClick() {
        val state = _state.value
        if (state.isLoading || competitionId.isBlank()) return

        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val result = addParticipant(
                competitionId = competitionId,
                name = state.name,
                group = state.group,
                order = state.order.toIntOrNull() ?: 0,
            )

            when (result) {
                is AppResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _effect.emit(ParticipantFormEffect.NavigateBack)
                }

                is AppResult.Error -> {
                    val message = when (result) {
                        is AppResult.Error.Validation -> result.message
                        is AppResult.Error.Remote -> result.message
                    }

                    _state.update {
                        it.copy(isLoading = false)
                    }
                    _effect.emit(
                        ParticipantFormEffect.ShowSnackbar(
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