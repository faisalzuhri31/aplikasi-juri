package com.sarah.features.admin.statistics

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.GetDetailPenilaianKelompokUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailPenilaianViewModel @Inject constructor(
    private val getDetailPenilaian: GetDetailPenilaianKelompokUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val navigationParams = savedStateHandle.toRoute<DetailPenilaianNavigation>()
    
    private val _state = MutableStateFlow(DetailPenilaianUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<DetailPenilaianEffect>()
    val effect = _effect.asSharedFlow()

    init {
        loadData()
    }

    fun onEvent(event: DetailPenilaianEvent) {
        when (event) {
            is DetailPenilaianEvent.OnPesertaTap -> {
                _state.update { it.copy(selectedPesertaId = event.pesertaId) }
            }
            DetailPenilaianEvent.OnExpandedPesertaClose -> {
                _state.update { it.copy(selectedPesertaId = null) }
            }
            is DetailPenilaianEvent.OnSessionFilterChange -> {
                _state.update { it.copy(sessionFilter = event.filter) }
                loadData()
            }
            is DetailPenilaianEvent.OnSortChange -> {
                _state.update { it.copy(sortBy = event.sort) }
            }
            is DetailPenilaianEvent.OnNotesToggle -> {
                _state.update { 
                    val current = it.expandedNotesMovementIds
                    val next = if (current.contains(event.movementId)) {
                        current - event.movementId
                    } else {
                        current + event.movementId
                    }
                    it.copy(expandedNotesMovementIds = next)
                }
            }
            DetailPenilaianEvent.OnBackPressed -> {
                viewModelScope.launch {
                    _effect.emit(DetailPenilaianEffect.NavigateBack)
                }
            }
            DetailPenilaianEvent.OnRefresh -> {
                loadData()
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = getDetailPenilaian(
                competitionId = navigationParams.competitionId,
                groupId = navigationParams.groupId,
                sessionFilter = _state.value.sessionFilter
            )
            
            when (result) {
                is AppResult.Success -> {
                    _state.update { it.copy(isLoading = false, data = result.data) }
                }
                is AppResult.Error.Remote -> {
                    _state.update { it.copy(isLoading = false, error = result.message) }
                }
                is AppResult.Error.Validation -> {
                    _state.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }
}
