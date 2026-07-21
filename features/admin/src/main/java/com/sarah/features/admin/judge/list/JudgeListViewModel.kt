package com.sarah.features.admin.judge.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.usecase.ObserveJudgesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.CancellationException
import javax.inject.Inject

@HiltViewModel
class JudgeListViewModel @Inject constructor(
    observeJudges: ObserveJudgesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(JudgeListUiState())
    val state: StateFlow<JudgeListUiState> = _state.asStateFlow()

    private val _effect = Channel<JudgeListEffect>(Channel.BUFFERED)
    val effect get() = _effect.receiveAsFlow()

    init {
        observeJudges()
            .onEach { judges ->
                _state.update { it.copy(judges = judges, isLoading = false) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                android.util.Log.e("FIRESTORE_SILENT", "Error observing judges: ${e.message}")
                _state.update { it.copy(isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun onAddClick() {
        _effect.trySend(JudgeListEffect.NavigateToCreate)
    }

    fun onJudgeClick(uid: String) {
        _effect.trySend(JudgeListEffect.NavigateToEdit(uid))
    }
}