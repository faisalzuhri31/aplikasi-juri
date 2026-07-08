package com.sarah.features.admin.judge.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.usecase.ObserveJudgesUseCase
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JudgeListViewModel @Inject constructor(
    observeJudges: ObserveJudgesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(JudgeListUiState())
    val state: StateFlow<JudgeListUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<JudgeListEffect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effect get() = _effect.asSharedFlow()

    init {
        observeJudges()
            .onEach { judges ->
                _state.update { it.copy(judges = judges, isLoading = false) }
            }
            .catch { e ->
                _state.update {
                    it.copy(isLoading = false)
                }

                _effect.emit(
                    JudgeListEffect.ShowSnackbar(
                        SnackbarData(
                            message = e.localizedMessage ?: "Gagal memuat data juri",
                            type = SnackbarType.ERROR,
                        )
                    )
                )
            }
            .launchIn(viewModelScope)
    }

    fun onAddClick() {
        viewModelScope.launch { _effect.emit(JudgeListEffect.NavigateToCreate) }
    }

    fun onJudgeClick(uid: String) {
        viewModelScope.launch { _effect.emit(JudgeListEffect.NavigateToEdit(uid)) }
    }
}