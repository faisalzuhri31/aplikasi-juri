package com.sarah.features.admin.participant.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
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
class ParticipantListViewModel @Inject constructor(
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeParticipants: ObserveParticipantsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ParticipantListUiState())
    val state: StateFlow<ParticipantListUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<ParticipantListEffect>(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effect get() = _effect.asSharedFlow()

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

                _effect.emit(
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
            is ParticipantListEvent.OnAddClick -> onAddClick()
        }
    }

    fun onGroupFilterSelect(group: String?) {
        _state.update { it.copy(selectedGroup = group) }
    }

    fun onAddClick() = viewModelScope.launch {
        _effect.emit(ParticipantListEffect.NavigateToCreate)
    }
}