package com.sarah.features.judge.scoring

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.constant.REQUIRED_JUDGE_COUNT
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.model.Score
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.CompleteAndCascadeUseCase
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.NextMovementUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveCabangUseCase
import com.sarah.domain.usecase.ObserveMovementsUseCase
import com.sarah.domain.usecase.ObserveMyScoreUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import com.sarah.domain.usecase.ObserveRoundsUseCase
import com.sarah.domain.usecase.ObserveSessionUseCase
import com.sarah.domain.usecase.SetMovementReadyUseCase
import com.sarah.domain.usecase.SubmitScoreUseCase
import com.sarah.uikit.ui.component.SnackbarData
import com.sarah.uikit.ui.component.SnackbarType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ScoringViewModel @Inject constructor(
    private val setMovementReady: SetMovementReadyUseCase,
    private val nextMovement: NextMovementUseCase,
    private val submitScore: SubmitScoreUseCase,
    private val completeAndCascadeUseCase: CompleteAndCascadeUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val observeMyScore: ObserveMyScoreUseCase,
    private val observeCabang: ObserveCabangUseCase,
    private val observeRounds: ObserveRoundsUseCase,
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    observeParticipants: ObserveParticipantsUseCase,
    observeMovements: ObserveMovementsUseCase,
    observeSession: ObserveSessionUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(ScoringUiState())
    val state: StateFlow<ScoringUiState> = _state.asStateFlow()

    val effect = MutableSharedFlow<ScoringEffect>(
        replay = 1, extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private var activeCompetitionId: String? = null
    private var allGroups: List<String> = emptyList()
    private var allCabangIds: List<String> = emptyList()
    private var allRoundIdsInCabang: List<String> = emptyList()
    private val participantId: String = savedStateHandle
        .toRoute<ScoringNavigation>().participantId.orEmpty()

    init {
        viewModelScope.launch {
            val user = getCurrentUser()
            _state.update { it.copy(currentUserUid = user?.uid ?: "") }

            val uid = user?.uid ?: return@launch
            observeActiveCompetition()
                .filterNotNull()
                .flatMapLatest { competition ->
                    observeSession(competition.id).filterNotNull()
                        .map { session -> competition.id to session.activeJudgingSessionId }
                }
                .distinctUntilChanged()
                .filter { (_, sessionId) -> sessionId.isNotBlank() }
                .flatMapLatest { (competitionId, sessionId) ->
                    observeMyScore(competitionId, participantId, uid, sessionId)
                }
                .onEach { existingScore ->
                    if (existingScore?.isSubmitted == true) {
                        effect.emit(ScoringEffect.NavigateBackToGroupSelection)
                        return@onEach
                    }
                    if (existingScore != null) {
                        _state.update {
                            it.copy(scoreInputs = existingScore.movements, isSubmitted = existingScore.isSubmitted)
                        }
                    }
                }
                .catch { }
                .launchIn(viewModelScope)
        }

        observeActiveCompetition()
            .onEach { competition -> activeCompetitionId = competition?.id }
            .filterNotNull()
            .flatMapLatest { competition ->
                observeSession(competition.id).filterNotNull()
                    .map { session -> Triple(competition.id, session.activeCabangId, session.activeJudgingSessionId) }
            }
            .distinctUntilChanged()
            .filter { (_, cabangId, roundId) -> cabangId.isNotBlank() && roundId.isNotBlank() }
            .flatMapLatest { (competitionId, cabangId, roundId) ->
                observeMovements(competitionId, cabangId, roundId)
            }
            .distinctUntilChanged()
            .onEach { movements -> _state.update { it.copy(movements = movements) } }
            .catch { }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeCabang(competition.id) }
            .onEach { cabangList -> allCabangIds = cabangList.map { it.id } }
            .catch { }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition ->
                observeSession(competition.id).filterNotNull()
                    .map { session -> competition.id to session.activeCabangId }
            }
            .distinctUntilChanged()
            .filter { (_, cabangId) -> cabangId.isNotBlank() }
            .flatMapLatest { (competitionId, cabangId) -> observeRounds(competitionId, cabangId) }
            .onEach { roundList -> allRoundIdsInCabang = roundList.map { it.id } }
            .catch { }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeParticipants(competition.id) }
            .distinctUntilChanged()
            .onEach { participants ->
                allGroups = participants.map { it.group.trim() }.filter { it.isNotEmpty() }.distinct()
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
                _state.update { it.copy(session = session) }

                if (session.phase == SessionPhase.SESSION_SELECTION) {
                    effect.emit(ScoringEffect.NavigateBackToSessionSelection)
                } else if (session.phase == SessionPhase.CABANG_SELECTION) {
                    effect.emit(ScoringEffect.NavigateBackToGroupSelection)
                } else if (session.phase == SessionPhase.GROUP_SELECTION) {
                    effect.emit(ScoringEffect.NavigateBackToGroupSelection)
                }

                if (session.readyJudges.size >= REQUIRED_JUDGE_COUNT && session.phase == SessionPhase.SCORING) {
                    handleAllReady()
                }
            }
            .catch { }
            .launchIn(viewModelScope)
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

    private fun onScoreSelect(movementId: String, value: Int?) {
        if (_state.value.isSubmitted) return
        _state.update {
            val newInputs = it.scoreInputs.toMutableMap()
            if (value == null) newInputs.remove(movementId) else newInputs[movementId] = value
            it.copy(scoreInputs = newInputs)
        }
    }

    private fun onReadyToNextClick() {
        val competitionId = activeCompetitionId ?: return
        val judgeUid = _state.value.currentUserUid
        if (_state.value.isCurrentUserReady) return
        viewModelScope.launch { setMovementReady(competitionId, judgeUid) }
    }

    private fun handleAllReady() {
        val competitionId = activeCompetitionId ?: return
        val state = _state.value
        val movements = state.movements
        val currentIndex = state.session?.currentMovementIndex ?: 0
        val nextIndex = currentIndex + 1
        val group = state.session?.activeGroup.orEmpty()
        val cabangId = state.session?.activeCabangId.orEmpty()
        val roundId = state.session?.activeJudgingSessionId.orEmpty()

        viewModelScope.launch {
            if (nextIndex < movements.size) {
                val nextMov = movements[nextIndex]
                nextMovement(competitionId, nextMov.id, nextIndex)
            } else {
                completeAndCascadeUseCase(
                    competitionId, group, cabangId, roundId,
                    allRoundIdsInCabang, allCabangIds,
                )
            }
        }
    }

    private fun onSubmitClick() {
        val competitionId = activeCompetitionId ?: return
        val state = _state.value
        val user = state.currentUserUid
        val sessionId = state.session?.activeJudgingSessionId.orEmpty()
        if (state.isLoading || state.isSubmitted || participantId.isBlank() || sessionId.isBlank()) return

        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val currentUser = getCurrentUser() ?: return@launch
            val score = Score(
                judgeId = user, judgeName = currentUser.displayName, judgeNumber = currentUser.judgeNumber,
                sessionId = sessionId, movements = state.scoreInputs, totalError = state.totalError,
                isSubmitted = true, submittedAt = System.currentTimeMillis(),
            )
            when (val result = submitScore(competitionId, participantId, score)) {
                is AppResult.Success -> {
                    _state.update { it.copy(isLoading = false, isSubmitted = true) }
                    effect.emit(ScoringEffect.ShowSnackbar(SnackbarData("Nilai berhasil disimpan", SnackbarType.SUCCESS)))
                }
                is AppResult.Error.Remote -> {
                    _state.update { it.copy(isLoading = false) }
                    effect.emit(ScoringEffect.ShowSnackbar(SnackbarData(result.message, SnackbarType.ERROR)))
                }
                else -> _state.update { it.copy(isLoading = false) }
            }
        }
    }
}