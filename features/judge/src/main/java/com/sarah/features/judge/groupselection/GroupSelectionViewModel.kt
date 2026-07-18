package com.sarah.features.judge.groupselection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import com.sarah.domain.usecase.ObserveSessionUseCase
import com.sarah.domain.usecase.SetGroupReadyUseCase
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
class GroupSelectionViewModel @Inject constructor(
    private val setGroupReady: SetGroupReadyUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeParticipants: ObserveParticipantsUseCase,
    observeSession: ObserveSessionUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(GroupSelectionUiState())
    val state: StateFlow<GroupSelectionUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<GroupSelectionEffect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effect get() = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            val user = getCurrentUser()
            _state.update { it.copy(currentUserUid = user?.uid ?: "") }
        }

        observeActiveCompetition()
            .onEach { competition ->
                val compId = competition?.id
                _state.update { it.copy(activeCompetitionId = compId) }
            }
            .filterNotNull()
            .flatMapLatest { competition ->
                observeParticipants(competition.id)
            }
            .distinctUntilChanged()
            .onEach { participants ->
                val groups = participants
                    .map { it.group.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .sorted()
                _state.update { it.copy(groups = groups) }
            }
            .catch { }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeSession(competition.id) }
            .filterNotNull()
            .distinctUntilChanged()
            .onEach { session ->
                _state.update { it.copy(session = session) }
                if (session.phase == SessionPhase.PARTICIPANT_SELECTION || 
                    session.phase == SessionPhase.SCORING
                ) {
                    _effect.emit(GroupSelectionEffect.NavigateToParticipantSelection)
                }

                if (session.phase == SessionPhase.SESSION_SELECTION) {
                    _effect.emit(GroupSelectionEffect.NavigateToSessionSelection)
                }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: GroupSelectionEvent) {
        when (event) {
            is GroupSelectionEvent.OnReadyClick -> onReadyClick(event.group)
        }
    }

    private fun onReadyClick(group: String) {
        val competitionId = _state.value.activeCompetitionId ?: return
        val judgeUid = _state.value.currentUserUid
        if (judgeUid.isBlank() || _state.value.isReady(group)) return

        _state.update { it.copy(loadingGroup = group) }

        viewModelScope.launch {
            when (val result = setGroupReady(competitionId, judgeUid, group)) {
                is AppResult.Success -> {
                    _state.update { it.copy(loadingGroup = null) }
                }

                is AppResult.Error.Remote -> {
                    _state.update {
                        it.copy(loadingGroup = null)
                    }

                    _effect.emit(
                        GroupSelectionEffect.ShowSnackbar(
                            SnackbarData(
                                message = result.message,
                                type = SnackbarType.ERROR
                            )
                        )
                    )
                }

                else -> _state.update { it.copy(loadingGroup = null) }
            }
        }
    }
}
