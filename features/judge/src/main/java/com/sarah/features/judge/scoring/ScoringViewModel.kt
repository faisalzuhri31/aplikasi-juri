package com.sarah.features.judge.scoring

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.constant.REQUIRED_JUDGE_COUNT
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.model.Participant
import com.sarah.domain.model.Score
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.CompleteAndCascadeUseCase
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.NextMovementUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveCabangUseCase
import com.sarah.domain.usecase.ObserveMovementsUseCase
import com.sarah.domain.usecase.ObserveMyScoreUseCase
import com.sarah.domain.usecase.ObserveMyScoresUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import com.sarah.domain.usecase.ObserveRoundsUseCase
import com.sarah.domain.usecase.ObserveSessionUseCase
import com.sarah.domain.usecase.SaveScoreProgressUseCase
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
    private val saveScoreProgress: SaveScoreProgressUseCase,
    private val completeAndCascadeUseCase: CompleteAndCascadeUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val observeMyScore: ObserveMyScoreUseCase,
    private val observeMyScores: ObserveMyScoresUseCase,
    private val observeCabang: ObserveCabangUseCase,
    private val observeRounds: ObserveRoundsUseCase,
    observeActiveCompetition: ObserveActiveCompetitionUseCase,
    private val observeParticipants: ObserveParticipantsUseCase,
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
    private var allParticipants: List<Participant> = emptyList()
    private var allGroups: List<String> = emptyList()
    private var allCabangIds: List<String> = emptyList()
    private var allRoundIdsInCabang: List<String> = emptyList()
    private var cabangToRoundIds: Map<String, List<String>> = emptyMap()
    private var mySubmittedScores: List<Score> = emptyList()
    private val participantId: String = savedStateHandle
        .toRoute<ScoringNavigation>().participantId.orEmpty()

    init {
        viewModelScope.launch {
            val user = getCurrentUser()
            _state.update { it.copy(currentUserUid = user?.uid ?: "") }

            val uid = user?.uid ?: return@launch

            observeMyScores(uid)
                .onEach { mySubmittedScores = it }
                .launchIn(viewModelScope)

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
                        _state.update { it.copy(isSubmitted = true) }
                    }
                    if (existingScore != null) {
                        _state.update {
                            it.copy(scoreInputs = existingScore.movements)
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
            .flatMapLatest { competition -> observeCabang(competition.id).map { competition.id to it } }
            .onEach { (competitionId, cabangList) ->
                allCabangIds = cabangList.map { it.id }
                cabangList.forEach { cabang ->
                    observeRounds(competitionId, cabang.id)
                        .onEach { rounds ->
                            val newMap = cabangToRoundIds.toMutableMap()
                            newMap[cabang.id] = rounds.map { it.id }
                            cabangToRoundIds = newMap
                        }.launchIn(viewModelScope)
                }
            }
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
                allParticipants = participants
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
                val prevMovementIndex = _state.value.session?.currentMovementIndex
                if (prevMovementIndex != null && prevMovementIndex != session.currentMovementIndex) {
                    _state.update { it.copy(isCurrentMovementSaved = false) }
                }

                _state.update { it.copy(session = session) }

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
            is ScoringEvent.OnInputScore -> onInputScore(event.movementId, event.value)
            is ScoringEvent.OnReadyToNextClick -> onReadyToNextClick()
            is ScoringEvent.OnNextStepClick -> onNextStepClick()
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
            it.copy(scoreInputs = newInputs, isCurrentMovementSaved = false)
        }
    }

    private fun onInputScore(movementId: String, value: Int) {
        val competitionId = activeCompetitionId ?: return
        val state = _state.value
        if (state.isSubmitted || state.isInputLoading || participantId.isBlank()) return

        // TODO: remove debug log
        android.util.Log.d("FLOW_DEBUG", "Input Nilai diklik. movementId=$movementId, value=$value, uid=${com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid}")

        _state.update { it.copy(isInputLoading = true) }

        viewModelScope.launch {
            val user = getCurrentUser() ?: return@launch
            val sessionId = state.session?.activeJudgingSessionId.orEmpty()
            
            val newInputs = state.scoreInputs.toMutableMap()
            newInputs[movementId] = value
            val totalError = newInputs.values.sum()

            val score = Score(
                judgeId = user.uid,
                judgeName = user.displayName,
                judgeNumber = user.judgeNumber,
                sessionId = sessionId,
                movements = newInputs,
                totalError = totalError,
                isSubmitted = false,
                submittedAt = null,
                groupId = state.session?.activeGroup.orEmpty(),
                participantId = participantId,
                competitionId = competitionId,
            )
            val result = saveScoreProgress(competitionId, participantId, score)
            // TODO: remove debug log
            android.util.Log.d("FLOW_DEBUG", "SaveScoreProgress result: $result")

            when (result) {
                is AppResult.Success -> {
                    _state.update { it.copy(isInputLoading = false, isCurrentMovementSaved = true) }
                    effect.emit(ScoringEffect.ShowSnackbar(SnackbarData("Nilai tersimpan", SnackbarType.SUCCESS)))
                }
                is AppResult.Error.Remote -> {
                    _state.update { it.copy(isInputLoading = false) }
                    effect.emit(ScoringEffect.ShowSnackbar(SnackbarData(result.message, SnackbarType.ERROR)))
                }
                else -> _state.update { it.copy(isInputLoading = false) }
            }
        }
    }

    private fun onReadyToNextClick() {
        val competitionId = activeCompetitionId ?: return
        val judgeUid = _state.value.currentUserUid
        if (_state.value.isCurrentUserReady) return
        viewModelScope.launch { setMovementReady(competitionId, judgeUid) }
    }

    private fun onNextStepClick() {
        val competitionId = activeCompetitionId ?: return
        val state = _state.value
        val user = state.currentUserUid
        val session = state.session ?: return
        val sessionId = session.activeJudgingSessionId
        if (state.isLoading || state.isSubmitted || participantId.isBlank() || sessionId.isBlank()) return

        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val currentUser = getCurrentUser() ?: return@launch
            val score = Score(
                judgeId = user,
                judgeName = currentUser.displayName,
                judgeNumber = currentUser.judgeNumber,
                sessionId = sessionId,
                movements = state.scoreInputs,
                totalError = state.totalError,
                isSubmitted = true,
                submittedAt = System.currentTimeMillis(),
                groupId = state.session?.activeGroup.orEmpty(),
                participantId = participantId,
                competitionId = competitionId,
            )

            // 4a. Set Score.isSubmitted = true
            when (val result = submitScore(competitionId, participantId, score)) {
                is AppResult.Success -> {
                    _state.update { it.copy(isLoading = false, isSubmitted = true) }

                    // 4b. Defensive check: Masih ada peserta belum diklaim?
                    val activeGroup = session.activeGroup
                    val allClaimed = allParticipants
                        .filter { it.group == activeGroup }
                        .all { p -> session.assignedJudges.values.contains(p.id) }

                    if (!allClaimed) {
                        effect.emit(
                            ScoringEffect.ShowSnackbar(
                                SnackbarData(
                                    "Warning: Masih ada peserta belum diklaim!",
                                    SnackbarType.ERROR
                                )
                            )
                        )
                        return@launch
                    }

                    // Trigger global phase advance (idempotent)
                    completeAndCascadeUseCase(
                        competitionId, activeGroup, session.activeCabangId, sessionId,
                        allRoundIdsInCabang, allCabangIds,
                    )

                    // 4c. Individual navigation
                    val currentRoundId = sessionId
                    val roundsLeftInCabang = allRoundIdsInCabang.filter { id ->
                        id != currentRoundId && !mySubmittedScores.any { it.sessionId == id }
                    }

                    if (roundsLeftInCabang.isNotEmpty()) {
                        effect.emit(
                            ScoringEffect.NavigateToSessionSelection(
                                isBrowsing = true,
                                groupId = activeGroup
                            )
                        )
                    } else {
                        // All sessions in branch done
                        val otherCabangWithRoundsLeft = cabangToRoundIds.filter { (cabangId, roundIds) ->
                            cabangId != session.activeCabangId && roundIds.any { rid ->
                                !mySubmittedScores.any { it.sessionId == rid && it.groupId == activeGroup }
                            }
                        }

                        if (otherCabangWithRoundsLeft.isNotEmpty()) {
                            effect.emit(
                                ScoringEffect.NavigateToCabangSelection(
                                    isBrowsing = true,
                                    groupId = activeGroup
                                )
                            )
                        } else {
                            effect.emit(ScoringEffect.NavigateToGroupSelection(isBrowsing = true))
                        }
                    }
                }

                is AppResult.Error.Remote -> {
                    _state.update { it.copy(isLoading = false) }
                    effect.emit(ScoringEffect.ShowSnackbar(SnackbarData(result.message, SnackbarType.ERROR)))
                }

                else -> _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun handleAllReady() {
        val competitionId = activeCompetitionId ?: return
        val state = _state.value
        val movements = state.movements
        val currentIndex = state.session?.currentMovementIndex ?: 0
        val nextIndex = currentIndex + 1

        if (nextIndex < movements.size) {
            viewModelScope.launch {
                val nextMov = movements[nextIndex]
                nextMovement(competitionId, nextMov.id, nextIndex)
            }
        }
        // completeAndCascade dipindahkan ke onNextStepClick (gerakan terakhir)
    }
}
