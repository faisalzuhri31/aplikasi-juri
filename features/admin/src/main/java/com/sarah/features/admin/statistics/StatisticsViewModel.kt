package com.sarah.features.admin.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveCompetitionStatisticsUseCase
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
import java.util.concurrent.CancellationException
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatisticsViewModel @Inject constructor(
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeCompetitionStatistics: ObserveCompetitionStatisticsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(StatisticsUiState())
    val state: StateFlow<StatisticsUiState> = _state.asStateFlow()

    private val _effect = Channel<StatisticsEffect>(Channel.BUFFERED)
    val effect get() = _effect.receiveAsFlow()

    init {
        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeCompetitionStatistics(competition.id) }
            .distinctUntilChanged()
            .onEach { stats ->
                android.util.Log.d("STATS_CALC", "ViewModel received new stats: branchCount=${stats.branchStats.size}")
                _state.update { it.copy(stats = stats, isLoading = false) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                android.util.Log.e("FIRESTORE_CRITICAL", "Error observing statistics: ${e.message}")
                _state.update { it.copy(isLoading = false, isError = true, errorMessage = e.localizedMessage) }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: StatisticsEvent) {
        when (event) {
            is StatisticsEvent.OnGroupFilterSelect -> onGroupFilterSelect(event.group)
            StatisticsEvent.OnNavigateBack -> onNavigateBack()
            is StatisticsEvent.OnCabangFilterSelect -> onCabangFilterSelect(event.cabangId)
        }
    }

    fun onGroupFilterSelect(group: String?) {
        _state.update { it.copy(selectedGroup = group) }
    }

    fun onCabangFilterSelect(cabangId: String?) {
        _state.update { it.copy(selectedCabangId = cabangId) }
    }

    fun onNavigateBack() {
        _effect.trySend(StatisticsEffect.NavigateBack)
    }
}
