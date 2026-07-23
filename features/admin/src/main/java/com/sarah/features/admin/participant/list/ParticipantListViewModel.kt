package com.sarah.features.admin.participant.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.DeleteParticipantUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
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
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ParticipantListViewModel @Inject constructor(
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeParticipants: ObserveParticipantsUseCase,
    private val deleteParticipant: DeleteParticipantUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ParticipantListUiState())
    val state: StateFlow<ParticipantListUiState> = _state.asStateFlow()

    private val _effect = Channel<ParticipantListEffect>(Channel.BUFFERED)
    val effect get() = _effect.receiveAsFlow()

    init {
        observeActiveCompetition()
            .filterNotNull()
            .onEach { competition -> _state.update { it.copy(competitionId = competition.id) } }
            .flatMapLatest { competition -> observeParticipants(competition.id) }
            .onEach { participants ->
                _state.update { it.copy(participants = participants, isLoading = false) }
            }
            .catch { e ->
                _state.update {
                    it.copy(isLoading = false)
                }

                _effect.trySend(
                    ParticipantListEffect.ShowSnackbar(
                        SnackbarData(
                            message = e.localizedMessage ?: "Gagal memuat data peserta",
                            type = SnackbarType.ERROR,
                        )
                    )
                )
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: ParticipantListEvent) {
        when (event) {
            is ParticipantListEvent.OnGroupFilterSelect -> onGroupFilterSelect(event.group)
            is ParticipantListEvent.OnDeleteClick -> onDeleteClick(event.participantId)
            is ParticipantListEvent.OnAddClick -> onAddClick()
        }
    }

    private fun onDeleteClick(participantId: String) {
        val competitionId = _state.value.competitionId ?: return
        viewModelScope.launch {
            when (val result = deleteParticipant(competitionId, participantId)) {
                is AppResult.Success -> {
                    _effect.trySend(
                        ParticipantListEffect.ShowSnackbar(
                            SnackbarData(
                                message = "Berhasil menghapus peserta",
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
                        ParticipantListEffect.ShowSnackbar(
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

    fun onGroupFilterSelect(group: String?) {
        _state.update { it.copy(selectedGroup = group) }
    }

    fun onAddClick() {
        _effect.trySend(ParticipantListEffect.NavigateToCreate)
    }
}