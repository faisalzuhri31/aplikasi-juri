package com.sarah.features.admin.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.enum.UserRole
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import com.sarah.domain.usecase.UpdatePresenceUseCase
import com.sarah.features.admin.attendance.section.AttendanceEvent
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AttendanceViewModel @Inject constructor(
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeParticipants: ObserveParticipantsUseCase,
    private val updatePresence: UpdatePresenceUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AttendanceUiState())
    val state: StateFlow<AttendanceUiState> = _state.asStateFlow()

    private val _effect = Channel<AttendanceEffect>(Channel.BUFFERED)
    val effect get() = _effect.receiveAsFlow()

    private val processingIds = mutableSetOf<String>()

    init {
        observeActiveCompetition()
            .filterNotNull()
            .onEach { competition -> _state.update { it.copy(competitionId = competition.id) } }
            .flatMapLatest { competition -> observeParticipants(competition.id) }
            .distinctUntilChanged()
            .onEach { participants ->
                _state.update { it.copy(participants = participants, isLoading = false) }
            }
            .catch { e ->
                _state.update {
                    it.copy(isLoading = false)
                }

                _effect.trySend(
                    AttendanceEffect.ShowSnackbar(
                        SnackbarData(
                            message = e.localizedMessage ?: "Gagal memuat data peserta",
                            type = SnackbarType.ERROR,
                        )
                    )
                )
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: AttendanceEvent) {
        when (event) {
            is AttendanceEvent.OnToggleAttendance -> onToggleAttendance(
                participantId = event.participantId,
                isPresent = event.isPresent
            )

            is AttendanceEvent.OnGroupFilterSelect -> onGroupFilterSelect(event.group)
        }
    }

    fun onGroupFilterSelect(group: String?) {
        _state.update { it.copy(selectedGroup = group) }
    }

    fun onToggleAttendance(participantId: String, isPresent: Boolean) {
        val competitionId = _state.value.competitionId ?: return

        if (participantId in processingIds) return
        
        viewModelScope.launch {
            val user = getCurrentUser()
            if (user?.role != UserRole.ADMIN) {
                _effect.trySend(
                    AttendanceEffect.ShowSnackbar(
                        SnackbarData(
                            message = "Hanya Admin yang dapat mengubah absensi",
                            type = SnackbarType.ERROR,
                        )
                    )
                )
                return@launch
            }

            processingIds.add(participantId)

            val previousState = _state.value.participants

            _state.update { currentState ->
                val updatedList = currentState.participants.map {
                    if (it.id == participantId) it.copy(isPresent = isPresent) else it
                }
                currentState.copy(participants = updatedList)
            }

            val result = updatePresence(
                competitionId = competitionId,
                participantId = participantId,
                isPresent = isPresent,
            )

            when(result) {
                is AppResult.Success -> {
                    _effect.trySend(
                        AttendanceEffect.ShowSnackbar(
                            SnackbarData(
                                message = result.data,
                                type = SnackbarType.SUCCESS,
                            )
                        )
                    )
                }
                is AppResult.Error -> {
                    _state.update { it.copy(participants = previousState) }

                    val errorMessage = when (result) {
                        is AppResult.Error.Validation -> result.message
                        is AppResult.Error.Remote -> result.message
                    }

                    _effect.trySend(
                        AttendanceEffect.ShowSnackbar(
                            SnackbarData(
                                message = errorMessage,
                                type = SnackbarType.ERROR,
                            )
                        )
                    )
                }
            }

            processingIds.remove(participantId)
        }
    }
}