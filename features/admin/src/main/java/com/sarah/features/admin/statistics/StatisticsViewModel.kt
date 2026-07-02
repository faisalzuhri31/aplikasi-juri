package com.sarah.features.admin.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveResultsUseCase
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
class StatisticsViewModel @Inject constructor(
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeResults: ObserveResultsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(StatisticsUiState())
    val state: StateFlow<StatisticsUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<StatisticsEffect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val effect get() = _effect.asSharedFlow()

    init {
        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeResults(competition.id) }
            .distinctUntilChanged()
            .onEach { results ->
                val rankedResults = results
                    .groupBy { it.participant.group }
                    .flatMap { (_, groupResults) ->
                        groupResults
                            .sortedBy { it.finalScore }
                            .mapIndexed { index, result ->
                                result.copy(rankInGroup = index + 1)
                            }
                    }
                _state.update { it.copy(results = rankedResults, isLoading = false) }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: StatisticsEvent) {
        when (event) {
            is StatisticsEvent.OnGroupFilterSelect -> onGroupFilterSelect(event.group)
            StatisticsEvent.OnNavigateBack -> onNavigateBack()
        }
    }

    fun onGroupFilterSelect(group: String?) {
        _state.update { it.copy(selectedGroup = group) }
    }

    fun onNavigateBack() {
        viewModelScope.launch { _effect.emit(StatisticsEffect.NavigateBack) }
    }
}