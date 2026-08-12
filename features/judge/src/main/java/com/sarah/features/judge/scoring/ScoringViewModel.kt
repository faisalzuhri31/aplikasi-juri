package com.sarah.features.judge.scoring

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sarah.domain.enum.SessionPhase
import com.sarah.domain.model.Participant
import com.sarah.domain.model.Score
import com.sarah.domain.result.AppResult
import com.sarah.domain.usecase.CompleteAndCascadeUseCase
import com.sarah.domain.usecase.GetCurrentUserUseCase
import com.sarah.domain.usecase.ObserveActiveCompetitionUseCase
import com.sarah.domain.usecase.ObserveCabangUseCase
import com.sarah.domain.usecase.ObserveMovementsUseCase
import com.sarah.domain.usecase.ObserveMyScoreUseCase
import com.sarah.domain.usecase.ObserveMyScoresUseCase
import com.sarah.domain.usecase.ObserveParticipantsUseCase
import com.sarah.domain.usecase.ObserveRoundsUseCase
import com.sarah.domain.usecase.ObserveSessionUseCase
import com.sarah.domain.usecase.SaveScoreProgressUseCase
import com.sarah.domain.usecase.SubmitScoreUseCase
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.CancellationException
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ScoringViewModel @Inject constructor(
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

    private val _effect = Channel<ScoringEffect>(Channel.BUFFERED)
    val effect get() = _effect.receiveAsFlow()

    private val navParams = savedStateHandle.toRoute<ScoringNavigation>()
    private val participantId = navParams.participantId
    private val roundId = navParams.roundId
    private val cabangId = navParams.cabangId
    private val groupId = navParams.groupId

    private var activeCompetitionId: String? = null
    private var allParticipants: List<Participant> = emptyList()
    private var allCabangIds: List<String> = emptyList()
    private var cabangToRoundIds: Map<String, List<String>> = emptyMap()
    private var mySubmittedScores: List<Score> = emptyList()

    init {
        _state.update { it.copy(currentRoundId = roundId) }

        viewModelScope.launch {
            val user = getCurrentUser()
            _state.update { it.copy(currentUserUid = user?.uid ?: "") }

            val uid = user?.uid ?: return@launch

            observeMyScores(uid)
                .onEach { mySubmittedScores = it }
                .catch { e ->
                    if (e is CancellationException) throw e
                    Log.e("FIRESTORE_SILENT", "Error observing scores: ${e.message}")
                }
                .launchIn(viewModelScope)

            observeActiveCompetition()
                .filterNotNull()
                .flatMapLatest { competition ->
                    observeMyScore(competition.id, participantId, uid, roundId)
                }
                .onEach { existingScore ->
                    if (existingScore?.isSubmitted == true) {
                        _state.update { it.copy(isSubmitted = true) }
                    }
                    if (existingScore != null) {
                        _state.update {
                            it.copy(
                                scoreInputs = existingScore.movements,
                                scoredMovementIds = existingScore.movements.keys
                            )
                        }
                        updateRemainingMovements()
                    }
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    Log.e(
                        "FIRESTORE_CRITICAL",
                        "Error observing my score: ${e.message}"
                    )
                    _state.update { it.copy(isLoading = false) }
                }
                .launchIn(viewModelScope)
        }

        observeActiveCompetition()
            .onEach { competition -> activeCompetitionId = competition?.id }
            .filterNotNull()
            .flatMapLatest { competition ->
                observeMovements(competition.id, cabangId, roundId)
            }
            .distinctUntilChanged()
            .onEach { movements -> 
                _state.update { it.copy(movements = movements) }
                updateRemainingMovements()
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error observing movements: ${e.message}")
            }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeCabang(competition.id).map { competition.id to it } }
            .onEach { (competitionId, cabangList) ->
                allCabangIds = cabangList.map { it.id }
                cabangList.forEach { cabangItem ->
                    observeRounds(competitionId, cabangItem.id)
                        .onEach { rounds ->
                            val newMap = cabangToRoundIds.toMutableMap()
                            newMap[cabangItem.id] = rounds.map { it.id }
                            cabangToRoundIds = newMap
                        }
                        .catch { e ->
                            if (e is CancellationException) throw e
                            Log.e(
                                "FIRESTORE_SILENT",
                                "Error observing rounds: ${e.message}"
                            )
                        }
                        .launchIn(viewModelScope)
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error in cabang flow: ${e.message}")
            }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeParticipants(competition.id) }
            .distinctUntilChanged()
            .onEach { participants ->
                allParticipants = participants
                val participant = participants.find { it.id == participantId }
                _state.update { it.copy(participant = participant) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error observing participants: ${e.message}")
            }
            .launchIn(viewModelScope)

        observeActiveCompetition()
            .filterNotNull()
            .flatMapLatest { competition -> observeSession(competition.id) }
            .filterNotNull()
            .onEach { session ->
                _state.update { it.copy(session = session) }

                if (_state.value.isSubmitted) {
                    when (session.phase) {
                        SessionPhase.SESSION_SELECTION -> {
                            _effect.trySend(ScoringEffect.NavigateToSessionSelection(
                                groupId = session.activeGroup,
                                cabangId = session.activeCabangId
                            ))
                        }
                        SessionPhase.CABANG_SELECTION -> {
                            _effect.trySend(ScoringEffect.NavigateToCabangSelection(groupId = session.activeGroup))
                        }
                        SessionPhase.GROUP_SELECTION -> {
                            _effect.trySend(ScoringEffect.NavigateToGroupSelection)
                        }
                        else -> { }
                    }
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error observing session: ${e.message}")
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: ScoringEvent) {
        when (event) {
            is ScoringEvent.OnScoreSelect -> onScoreSelect(event.movementId, event.value)
            is ScoringEvent.OnInputScore -> onInputScore(event.movementId, event.value)
            is ScoringEvent.OnNextStepClick -> onNextStepClick()
            is ScoringEvent.OnNextUnscored -> loadNextUnscored()
            is ScoringEvent.OnPreviousUnscored -> loadPreviousUnscored()
            is ScoringEvent.OnBackPressed -> {
                _state.update { it.copy(showConfirmBackDialog = true) }
            }
            is ScoringEvent.OnConfirmContinue -> {
                _state.update { it.copy(showConfirmBackDialog = false) }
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

        _state.update { it.copy(isInputLoading = true) }

        viewModelScope.launch {
            val user = getCurrentUser() ?: return@launch
            val newInputs = state.scoreInputs.toMutableMap()
            newInputs[movementId] = value
            val totalError = newInputs.values.sum()

            val score = Score(
                judgeId = user.uid,
                judgeName = user.displayName,
                judgeNumber = user.judgeNumber,
                sessionId = roundId,
                movements = newInputs,
                totalError = totalError,
                finalScore = 320.0 - totalError,
                isSubmitted = false,
                submittedAt = null,
                groupId = groupId,
                participantId = participantId,
                competitionId = competitionId,
            )
            when (val result = saveScoreProgress(competitionId, participantId, score)) {
                is AppResult.Success -> {
                    _state.update { 
                        it.copy(
                            isInputLoading = false, 
                            isCurrentMovementSaved = true,
                            scoredMovementIds = it.scoredMovementIds + movementId
                        ) 
                    }
                    updateRemainingMovements()
                    _effect.trySend(
                        ScoringEffect.ShowSnackbar(
                            SnackbarData("Nilai tersimpan", SnackbarType.SUCCESS)
                        )
                    )
                }
                is AppResult.Error.Remote -> {
                    _state.update { it.copy(isInputLoading = false) }
                    _effect.trySend(
                        ScoringEffect.ShowSnackbar(
                            SnackbarData(result.message, SnackbarType.ERROR)
                        )
                    )
                }
                else -> _state.update { it.copy(isInputLoading = false) }
            }
        }
    }

    private fun onNextStepClick() {
        val competitionId = activeCompetitionId ?: return
        val state = _state.value
        val user = state.currentUserUid

        if (state.isLoading || state.isSubmitted) return
        
        val allScored = state.movements.all { state.scoreInputs.containsKey(it.id) }
        if (!allScored) {
            _effect.trySend(ScoringEffect.ShowSnackbar(
                SnackbarData("Mohon isi semua gerakan sebelum selesai", SnackbarType.ERROR)
            ))
            return
        }

        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val currentUser = getCurrentUser() ?: return@launch
            val score = Score(
                judgeId = user,
                judgeName = currentUser.displayName,
                judgeNumber = currentUser.judgeNumber,
                sessionId = roundId,
                movements = state.scoreInputs,
                totalError = state.totalError,
                finalScore = 320.0 - state.totalError,
                isSubmitted = true,
                submittedAt = System.currentTimeMillis(),
                groupId = groupId,
                participantId = participantId,
                competitionId = competitionId,
            )

            when (val result = submitScore(competitionId, participantId, score)) {
                is AppResult.Success -> {
                    val allRoundIds = cabangToRoundIds[cabangId] ?: emptyList()
                    completeAndCascadeUseCase(
                        competitionId, groupId, cabangId, roundId,
                        allRoundIds, allCabangIds,
                    )
                    _state.update { it.copy(isLoading = false, isSubmitted = true) }
                }
                is AppResult.Error -> {
                    val errorMessage = when (result) {
                        is AppResult.Error.Validation -> result.message
                        is AppResult.Error.Remote -> result.message
                    }
                    _state.update { it.copy(isLoading = false) }
                    _effect.trySend(
                        ScoringEffect.ShowSnackbar(
                            SnackbarData(errorMessage, SnackbarType.ERROR)
                        )
                    )
                }
            }
        }
    }

    private fun loadNextUnscored() {
        _state.update {
            val nextIndex = (it.currentMovementIndex + 1).coerceAtMost(it.movements.size - 1)
            it.copy(currentMovementIndex = nextIndex)
        }
    }

    private fun loadPreviousUnscored() {
        _state.update {
            val prevIndex = (it.currentMovementIndex - 1).coerceAtLeast(0)
            it.copy(currentMovementIndex = prevIndex)
        }
    }

    private fun updateRemainingMovements() {
        _state.update {
            val remaining = it.movements.filter { m -> !it.scoreInputs.containsKey(m.id) }
            it.copy(remainingMovements = remaining)
        }
    }
}
