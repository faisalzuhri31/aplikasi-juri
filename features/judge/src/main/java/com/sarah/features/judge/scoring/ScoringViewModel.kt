package com.sarah.features.judge.scoring

import android.util.Log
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
import kotlinx.coroutines.DelicateCoroutinesApi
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
    private var allRoundIdsInCabang: List<String> = emptyList()
    private var cabangToRoundIds: Map<String, List<String>> = emptyMap()
    private var mySubmittedScores: List<Score> = emptyList()

    init {
        // Inisialisasi roundId ke state agar UI bisa menghitung readyCount saat nunggu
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
                            it.copy(scoreInputs = existingScore.movements)
                        }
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
            .onEach { movements -> _state.update { it.copy(movements = movements) } }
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
            .flatMapLatest { (competitionId) -> observeRounds(competitionId, cabangId) }
            .onEach { roundList -> allRoundIdsInCabang = roundList.map { it.id } }
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("FIRESTORE_SILENT", "Error observing rounds: ${e.message}")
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
                val currentState = _state.value
                val movements = currentState.movements
                
                _state.update { it.copy(session = session) }

                val prevMovementIndex = currentState.session?.currentMovementIndex
                if (prevMovementIndex != null && (prevMovementIndex != session.currentMovementIndex)) {
                    _state.update { it.copy(isCurrentMovementSaved = false) }
                }

                // 🚀 LOGIKA NAVIGASI BERSAMA (Synchronized Departure)
                // Hanya dieksekusi jika juri ini sudah mensubmit gerakan terakhirnya
                if (currentState.isSubmitted) {
                    when (session.phase) {
                        SessionPhase.SESSION_SELECTION -> {
                            android.util.Log.d("NAV_SYNC", "Synchronized: NavigateToSessionSelection")
                            _effect.trySend(ScoringEffect.NavigateToSessionSelection(
                                groupId = session.activeGroup,
                                cabangId = session.activeCabangId
                            ))
                        }
                        SessionPhase.CABANG_SELECTION -> {
                            android.util.Log.d("NAV_SYNC", "Synchronized: NavigateToCabangSelection")
                            _effect.trySend(ScoringEffect.NavigateToCabangSelection(groupId = session.activeGroup))
                        }
                        SessionPhase.GROUP_SELECTION -> {
                            android.util.Log.d("NAV_SYNC", "Synchronized: NavigateToGroupSelection")
                            _effect.trySend(ScoringEffect.NavigateToGroupSelection)
                        }
                        else -> { /* Masih menunggu kuorum */ }
                    }
                    return@onEach
                }

                val isLastMovement = movements.isNotEmpty() && (session.currentMovementIndex == movements.size - 1)

                if (movements.isNotEmpty() &&
                    !isLastMovement &&
                    session.readyJudges.size >= REQUIRED_JUDGE_COUNT &&
                    session.phase == SessionPhase.SCORING &&
                    session.activeJudgingSessionId == roundId
                ) {
                    handleAllReady()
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
            is ScoringEvent.OnReadyToNextClick -> onReadyToNextClick()
            is ScoringEvent.OnNextStepClick -> onNextStepClick()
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
                    _state.update { it.copy(isInputLoading = false, isCurrentMovementSaved = true) }
                    _effect.trySend(
                        ScoringEffect.ShowSnackbar(
                            SnackbarData(
                                "Nilai tersimpan",
                                SnackbarType.SUCCESS
                            )
                        )
                    )
                }

                is AppResult.Error.Remote -> {
                    _state.update { it.copy(isInputLoading = false) }
                    _effect.trySend(
                        ScoringEffect.ShowSnackbar(
                            SnackbarData(
                                result.message,
                                SnackbarType.ERROR
                            )
                        )
                    )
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

        if (state.isLoading || state.isSubmitted) return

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
                    // Update Firestore counter, tapi JANGAN navigasi dulu di sini.
                    // Navigasi akan dipicu oleh observer session saat kuorum tercapai.
                    completeAndCascadeUseCase(
                        competitionId, groupId, cabangId, roundId,
                        allRoundIdsInCabang, allCabangIds,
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
                            SnackbarData(
                                errorMessage,
                                SnackbarType.ERROR
                            )
                        )
                    )
                }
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
    }
}
