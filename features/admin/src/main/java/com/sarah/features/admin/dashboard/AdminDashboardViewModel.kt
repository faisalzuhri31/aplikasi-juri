package com.sarah.features.admin.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveJudgesUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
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
class AdminDashboardViewModel @Inject constructor(
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeParticipants: ObserveParticipantsUseCase,
    observeJudges: ObserveJudgesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AdminDashboardUiState())
    val state: StateFlow<AdminDashboardUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<AdminDashboardEffect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val effect get() = _effect.asSharedFlow()

    init {
        observeActiveCompetition()
            .onEach { competition ->
                _state.update { it.copy(competition = competition) }
            }
            .catch { }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeParticipants(competition.id) }
            .onEach { participants ->
                _state.update {
                    it.copy(
                        participantCount = participants.size,
                        presentCount = participants.count { p -> p.isPresent },
                        scoredCount = participants.count { p -> p.overallScoredJudgeCount >= 5 },
                    )
                }
            }
            .catch { }
            .launchIn(viewModelScope)

        observeJudges()
            .onEach { judges ->
                _state.update { it.copy(judgeCount = judges.size) }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: AdminDashboardEvent) {
        when (event) {
            AdminDashboardEvent.OnJudgeListClick -> onJudgeListClick()
            AdminDashboardEvent.OnParticipantListClick -> onParticipantListClick()
            AdminDashboardEvent.OnMovementListClick -> onMovementListClick()
            AdminDashboardEvent.OnStatisticsClick -> onStatisticsClick()
            AdminDashboardEvent.OnSessionListClick -> onSessionListClick()
        }
    }

    fun onJudgeListClick() {
        viewModelScope.launch { _effect.emit(AdminDashboardEffect.NavigateToJudgeList) }
    }

    fun onParticipantListClick() {
        viewModelScope.launch { _effect.emit(AdminDashboardEffect.NavigateToParticipantList) }
    }

    fun onMovementListClick() {
        viewModelScope.launch { _effect.emit(AdminDashboardEffect.NavigateToSessionList) }
    }

    fun onStatisticsClick() {
        viewModelScope.launch { _effect.emit(AdminDashboardEffect.NavigateToStatistics) }
    }

    fun onSessionListClick() {
        viewModelScope.launch { _effect.emit(AdminDashboardEffect.NavigateToSessionList) }
    }
}