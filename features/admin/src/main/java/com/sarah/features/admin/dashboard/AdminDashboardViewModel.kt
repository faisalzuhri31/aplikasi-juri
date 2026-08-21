package com.sarah.features.admin.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveJudgesUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.CancellationException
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

    private val _effect = Channel<AdminDashboardEffect>(Channel.BUFFERED)
    val effect get() = _effect.receiveAsFlow()

    init {
        observeActiveCompetition()
            .onEach { competition ->
                _state.update { it.copy(competition = competition) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                android.util.Log.e("FIRESTORE_SILENT", "Error observing competition: ${e.message}")
            }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeParticipants(competition.id) }
            .onEach { participants ->
                _state.update {
                    it.copy(
                        participantCount = participants.size,
                        presentCount = participants.count { p -> p.isPresent },
                        scoredCount = participants.count { p -> p.scoredJudgeCount >= 3 },
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                android.util.Log.e("FIRESTORE_SILENT", "Error observing participants: ${e.message}")
            }
            .launchIn(viewModelScope)

        observeJudges()
            .onEach { judges ->
                _state.update { it.copy(judgeCount = judges.size) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                android.util.Log.e("FIRESTORE_SILENT", "Error observing judges: ${e.message}")
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: AdminDashboardEvent) {
        when (event) {
            AdminDashboardEvent.OnJudgeListClick -> onJudgeListClick()
            AdminDashboardEvent.OnParticipantListClick -> onParticipantListClick()
            AdminDashboardEvent.OnMovementListClick -> onCabangListClick()
            AdminDashboardEvent.OnStatisticsClick -> onStatisticsClick()
            AdminDashboardEvent.OnSessionListClick -> onCabangListClick()
            AdminDashboardEvent.OnAttendanceClick -> onAttendanceClick()
        }
    }

    private fun onAttendanceClick() {
        _effect.trySend(AdminDashboardEffect.NavigateToAttendance)
    }

    fun onJudgeListClick() {
        _effect.trySend(AdminDashboardEffect.NavigateToJudgeList)
    }

    fun onParticipantListClick() {
        _effect.trySend(AdminDashboardEffect.NavigateToParticipantList)
    }

    fun onCabangListClick() {
        _effect.trySend(AdminDashboardEffect.NavigateToSessionList)
    }

    fun onStatisticsClick() {
        _effect.trySend(AdminDashboardEffect.NavigateToStatistics)
    }
}
