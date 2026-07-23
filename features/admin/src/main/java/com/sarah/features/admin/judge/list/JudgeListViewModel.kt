package com.sarah.features.admin.judge.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.DeleteJudgeUseCase
import com.sarah.domain.usecase.ObserveJudgesUseCase
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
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
import kotlinx.coroutines.launch
import java.util.concurrent.CancellationException
import javax.inject.Inject

@HiltViewModel
class JudgeListViewModel @Inject constructor(
    observeJudges: ObserveJudgesUseCase,
    private val deleteJudge: DeleteJudgeUseCase,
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

    fun onEvent(event: JudgeListEvent) {
        when (event) {
            JudgeListEvent.OnAddClick -> onAddClick()
            is JudgeListEvent.OnJudgeClick -> onJudgeClick(event.uid)
            is JudgeListEvent.OnDeleteClick -> onDeleteClick(event.uid, event.username)
        }
    }

    private fun onAddClick() {
        _effect.trySend(JudgeListEffect.NavigateToCreate)
    }

    private fun onJudgeClick(uid: String) {
        _effect.trySend(JudgeListEffect.NavigateToEdit(uid))
    }

    private fun onDeleteClick(uid: String, username: String) {
        viewModelScope.launch {
            when (val result = deleteJudge(uid, username)) {
                is AppResult.Success -> {
                    _effect.trySend(
                        JudgeListEffect.ShowSnackbar(
                            SnackbarData(
                                message = "Berhasil menghapus juri",
                                type = SnackbarType.SUCCESS,
                            )
                        )
                    )
                }

                is AppResult.Error -> {
                    val message = when (result) {
                        is AppResult.Error.Remote -> result.message
                        is AppResult.Error.Validation -> result.message
                    }
                    _effect.trySend(
                        JudgeListEffect.ShowSnackbar(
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
