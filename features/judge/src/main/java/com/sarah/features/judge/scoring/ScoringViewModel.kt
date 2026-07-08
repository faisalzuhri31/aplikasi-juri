package com.sarah.features.judge.scoring

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.model.Score
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.NextMovementUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveMovementsUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import com.sarah.domain.usecase.ObserveSessionUseCase
import com.sarah.domain.usecase.ResetSessionUseCase
import com.sarah.domain.usecase.SetMovementReadyUseCase
import com.sarah.domain.usecase.SubmitScoreUseCase
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ScoringViewModel @Inject constructor(
    private val setMovementReady: SetMovementReadyUseCase,
    private val nextMovement: NextMovementUseCase,
    private val submitScore: SubmitScoreUseCase,
    private val resetSession: ResetSessionUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeParticipants: ObserveParticipantsUseCase,
    observeMovements: ObserveMovementsUseCase,
    observeSession: ObserveSessionUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(ScoringUiState())
    val state: StateFlow<ScoringUiState> = _state.asStateFlow()

    val effect = MutableSharedFlow<ScoringEffect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private var activeCompetitionId: String? = null
    private var timerJob: Job? = null
    private val participantId: String = savedStateHandle
        .toRoute<ScoringNavigation>()
        .participantId.orEmpty()

    init {
        viewModelScope.launch {
            val user = getCurrentUser()
            _state.update { it.copy(currentUserUid = user?.uid ?: "") }
        }

        observeActiveCompetition()
            .onEach { competition -> activeCompetitionId = competition?.id }
            .filterNotNull()
            .flatMapLatest { competition -> observeMovements(competition.id) }
            .distinctUntilChanged()
            .onEach { movements -> _state.update { it.copy(movements = movements) } }
            .catch { }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeParticipants(competition.id) }
            .distinctUntilChanged()
            .onEach { participants ->
                val participant = participants.find { it.id == participantId }
                _state.update { it.copy(participant = participant) }
            }
            .catch { }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeSession(competition.id) }
            .filterNotNull()
            .onEach { session ->
                val prevIndex = _state.value.session?.currentMovementIndex
                _state.update { it.copy(session = session) }

                if (session.currentMovementIndex != prevIndex) {
                    startTimer(session.timerDurationSeconds)
                }

                if (session.phase == SessionPhase.GROUP_SELECTION) {
                    effect.emit(ScoringEffect.NavigateBackToGroupSelection)
                }

                if (session.readyJudges.size >= 5 &&
                    session.phase == SessionPhase.SCORING
                ) {
                    handleAllReady()
                }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    private fun startTimer(durationSeconds: Int) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = durationSeconds
            while (remaining >= 0) {
                _state.update { it.copy(timerSeconds = remaining) }
                delay(1000L.milliseconds)
                remaining--
            }
            if (!_state.value.isCurrentUserReady) {
                onReadyToNextClick()
            }
        }
    }

    fun onEvent(event: ScoringEvent) {
        when (event) {
            is ScoringEvent.OnScoreSelect -> onScoreSelect(event.movementId, event.value)
            is ScoringEvent.OnReadyToNextClick -> onReadyToNextClick()
            is ScoringEvent.OnSubmitClick -> onSubmitClick()
            is ScoringEvent.OnNavigateBackToGroupSelection -> {
                viewModelScope.launch { effect.emit(ScoringEffect.NavigateBackToGroupSelection) }
            }
        }
    }

    private fun onScoreSelect(movementId: String, value: Int) {
        if (_state.value.isSubmitted) return
        _state.update {
            it.copy(
                scoreInputs = it.scoreInputs.toMutableMap().also { map ->
                    map[movementId] = value
                }
            )
        }
    }

    private fun onReadyToNextClick() {
        val competitionId = activeCompetitionId ?: return
        val judgeUid = _state.value.currentUserUid
        if (_state.value.isCurrentUserReady) return

        viewModelScope.launch {
            setMovementReady(competitionId, judgeUid)
        }
    }

    private fun handleAllReady() {
        val competitionId = activeCompetitionId ?: return
        val state = _state.value
        val movements = state.movements
        val currentIndex = state.session?.currentMovementIndex ?: 0
        val nextIndex = currentIndex + 1

        viewModelScope.launch {
            if (nextIndex < movements.size) {
                val nextMovement = movements[nextIndex]
                nextMovement(competitionId, nextMovement.id, nextIndex)
            } else {
                resetSession(competitionId)
            }
        }
    }

    private fun onSubmitClick() {
        val competitionId = activeCompetitionId ?: return
        val state = _state.value
        val user = state.currentUserUid
        if (state.isLoading || state.isSubmitted || participantId.isBlank()) return

        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val currentUser = getCurrentUser() ?: return@launch

            val score = Score(
                judgeId = user,
                judgeName = currentUser.displayName,
                judgeNumber = currentUser.judgeNumber,
                movements = state.scoreInputs,
                totalError = state.totalError,
                isSubmitted = true,
                submittedAt = System.currentTimeMillis(),
            )

            when (val result = submitScore(competitionId, participantId, score)) {
                is AppResult.Success -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isSubmitted = true,
                        )
                    }

                    effect.emit(
                        ScoringEffect.ShowSnackbar(
                            SnackbarData(
                                "Nilai berhasil disimpan",
                                SnackbarType.SUCCESS,
                            ),
                        )
                    )
                }

                is AppResult.Error.Remote -> {
                    _state.update {
                        it.copy(isLoading = false)
                    }

                    effect.emit(
                        ScoringEffect.ShowSnackbar(
                            SnackbarData(
                                message = result.message,
                                type = SnackbarType.ERROR
                            )
                        )
                    )
                }

                else -> _state.update { it.copy(isLoading = false) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}