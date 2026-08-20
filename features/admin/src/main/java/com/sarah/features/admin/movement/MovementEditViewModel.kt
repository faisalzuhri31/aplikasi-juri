package com.sarah.features.admin.movement

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.model.Movement
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.AddMovementUseCase
import com.sarah.domain.usecase.ObserveMovementsUseCase
import com.sarah.domain.usecase.UpdateMovementUseCase
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import com.sarah.uikit.util.ImageCompressionUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovementEditViewModel @Inject constructor(
    application: Application,
    private val addMovement: AddMovementUseCase,
    private val updateMovement: UpdateMovementUseCase,
    private val observeMovements: ObserveMovementsUseCase,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val nav = savedStateHandle.toRoute<MovementEditNavigation>()
    
    private val _state = MutableStateFlow(
        MovementEditUiState(
            competitionId = nav.competitionId,
            cabangId = nav.cabangId,
            roundId = nav.roundId,
            movementId = nav.movementId
        )
    )
    val state: StateFlow<MovementEditUiState> = _state.asStateFlow()

    private val _effect = Channel<MovementEditEffect>(Channel.BUFFERED)
    val effect get() = _effect.receiveAsFlow()

    init {
        if (nav.movementId.isNotBlank()) {
            loadMovement()
        }
    }

    private fun loadMovement() {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val movements = observeMovements(nav.competitionId, nav.cabangId, nav.roundId).first()
                val movement = movements.find { it.id == nav.movementId }
                if (movement != null) {
                    _state.update {
                        it.copy(
                            name = movement.name,
                            imageBase64 = movement.imageBase64,
                            adminNotes = movement.adminNotes ?: "",
                            order = movement.order,
                            isLoading = false
                        )
                    }
                } else {
                    _state.update { it.copy(isLoading = false) }
                    _effect.trySend(MovementEditEffect.ShowSnackbar(SnackbarData("Gerakan tidak ditemukan", SnackbarType.ERROR)))
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false) }
                Log.e("MovementEditViewModel", "Error loading movement", e)
            }
        }
    }

    fun onEvent(event: MovementEditEvent) {
        when (event) {
            is MovementEditEvent.OnNameChange -> _state.update { it.copy(name = event.name) }
            is MovementEditEvent.OnImageSelected -> _state.update { it.copy(selectedImageUri = event.uri) }
            is MovementEditEvent.OnNotesChange -> _state.update { it.copy(adminNotes = event.notes) }
            is MovementEditEvent.OnSaveClick -> onSaveClick()
            is MovementEditEvent.OnBackClick -> _effect.trySend(MovementEditEffect.NavigateBack)
        }
    }

    private fun onSaveClick() {
        val currentState = _state.value
        if (!currentState.canSave || currentState.isSaving) return

        _state.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val imageBase64 = if (currentState.selectedImageUri != null) {
                ImageCompressionUtils.compressAndEncodeToBase64(getApplication(), currentState.selectedImageUri)
            } else {
                currentState.imageBase64
            }

            if (imageBase64 == null) {
                _state.update { it.copy(isSaving = false) }
                _effect.trySend(MovementEditEffect.ShowSnackbar(SnackbarData("Gagal memproses gambar", SnackbarType.ERROR)))
                return@launch
            }

            val result = if (currentState.isEditMode) {
                val movement = Movement(
                    id = currentState.movementId,
                    name = currentState.name,
                    order = currentState.order,
                    imageBase64 = imageBase64,
                    adminNotes = currentState.adminNotes
                )
                updateMovement(currentState.competitionId, currentState.cabangId, currentState.roundId, movement)
            } else {
                val movements = observeMovements(currentState.competitionId, currentState.cabangId, currentState.roundId).first()
                val nextOrder = (movements.maxOfOrNull { it.order } ?: 0) + 1
                addMovement(
                    competitionId = currentState.competitionId,
                    cabangId = currentState.cabangId,
                    roundId = currentState.roundId,
                    name = currentState.name,
                    order = nextOrder,
                    imageBase64 = imageBase64,
                    adminNotes = currentState.adminNotes
                )
            }

            when (result) {
                is AppResult.Success -> {
                    _state.update { it.copy(isSaving = false, isSuccess = true) }
                    _effect.trySend(MovementEditEffect.ShowSnackbar(SnackbarData("Berhasil menyimpan gerakan", SnackbarType.SUCCESS)))
                    _effect.trySend(MovementEditEffect.NavigateBack)
                }
                is AppResult.Error -> {
                    val message = when (result) {
                        is AppResult.Error.Remote -> result.message
                        is AppResult.Error.Validation -> result.message
                    }
                    _state.update { it.copy(isSaving = false) }
                    _effect.trySend(MovementEditEffect.ShowSnackbar(SnackbarData(message, SnackbarType.ERROR)))
                }
            }
        }
    }
}
