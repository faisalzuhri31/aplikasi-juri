package com.sarah.features.admin.cabang

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.model.Cabang
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.AddCabangUseCase
import com.sarah.domain.usecase.DeleteCabangUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveCabangUseCase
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
class CabangListViewModel @Inject constructor(
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeCabang: ObserveCabangUseCase,
    private val addCabang: AddCabangUseCase,
    private val deleteCabang: DeleteCabangUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CabangListUiState())
    val state: StateFlow<CabangListUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<CabangListEffect>(
        replay = 0, extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val effect get() = _effect.asSharedFlow()

    init {
        observeActiveCompetition()
            .onEach { competition -> _state.update { it.copy(competitionId = competition?.id) } }
            .filterNotNull()
            .flatMapLatest { competition -> observeCabang(competition.id) }
            .onEach { list -> _state.update { it.copy(cabangList = list, isLoading = false) } }
            .catch { e ->
                _state.update { it.copy(isLoading = false) }
                _effect.emit(CabangListEffect.ShowSnackbar(SnackbarData(e.localizedMessage ?: "Error", SnackbarType.ERROR)))
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: CabangListEvent) {
        when (event) {
            is CabangListEvent.OnAddClick -> onAddClick()
            is CabangListEvent.OnDeleteClick -> onDeleteClick(event.cabangId)
            is CabangListEvent.OnCabangClick -> onCabangClick(event.cabangId)
            is CabangListEvent.OnNameChange -> onNameChange(event.name)
            CabangListEvent.OnBackClick -> viewModelScope.launch { _effect.emit(CabangListEffect.NavigateBack) }
        }
    }

    private fun onNameChange(name: String) { _state.update { it.copy(newName = name) } }

    private fun onAddClick() {
        val competitionId = _state.value.competitionId ?: return
        val name = _state.value.newName
        if (name.isBlank() || _state.value.isAdding) return

        _state.update { it.copy(isAdding = true) }
        viewModelScope.launch {
            val order = _state.value.cabangList.size + 1
            when (val result = addCabang(competitionId, name, order)) {
                is AppResult.Success -> _state.update { it.copy(isAdding = false, newName = "") }
                is AppResult.Error.Remote -> {
                    _state.update { it.copy(isAdding = false) }
                    _effect.emit(CabangListEffect.ShowSnackbar(SnackbarData(result.message, SnackbarType.ERROR)))
                }
                else -> _state.update { it.copy(isAdding = false) }
            }
        }
    }

    private fun onDeleteClick(cabangId: String) {
        val competitionId = _state.value.competitionId ?: return
        viewModelScope.launch { deleteCabang(competitionId, cabangId) }
    }

    private fun onCabangClick(cabangId: String) {
        viewModelScope.launch { _effect.emit(CabangListEffect.NavigateToRoundList(cabangId)) }
    }
}
