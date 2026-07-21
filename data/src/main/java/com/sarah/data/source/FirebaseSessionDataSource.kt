package com.sarah.data.source

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.sarah.data.mapper.toDomain
import com.sarah.data.model.SessionDto
import com.sarah.domain.constant.REQUIRED_JUDGE_COUNT
import com.sarah.domain.model.Session
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

private const val COLLECTION_COMPETITIONS = "competitions"
private const val COLLECTION_SESSION = "session"
private const val SESSION_DOC = "current"
private const val TOTAL_JUDGES = REQUIRED_JUDGE_COUNT

@Singleton
class FirebaseSessionDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    private fun sessionRef(competitionId: String) = firestore
        .collection(COLLECTION_COMPETITIONS)
        .document(competitionId)
        .collection(COLLECTION_SESSION)
        .document(SESSION_DOC)

    fun observeSession(competitionId: String): Flow<Session?> = callbackFlow {
        val listener = sessionRef(competitionId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { trySend(null); return@addSnapshotListener }
                trySend(snapshot?.toObject(SessionDto::class.java)?.toDomain())
            }
        awaitClose { listener.remove() }
    }

    private suspend fun voteAndAdvance(
        competitionId: String,
        judgeUid: String,
        value: String,
        nextPhase: String,
        onAgreed: (MutableMap<String, Any>) -> Unit,
    ): AppResult<Unit> {
        return try {
            firestore.runTransaction { transaction ->
                val ref = sessionRef(competitionId)
                val dto = transaction.get(ref).toObject(SessionDto::class.java) ?: return@runTransaction

                val selections = dto.phaseSelections.toMutableMap()
                selections[judgeUid] = value

                val readyList = dto.readyJudges.toMutableList()
                if (!readyList.contains(judgeUid)) {
                    readyList.add(judgeUid)
                }

                val allAgree = readyList.size >= TOTAL_JUDGES && selections.values.distinct().size == 1

                if (allAgree) {
                    val updates: MutableMap<String, Any> = mutableMapOf(
                        "phaseSelections" to emptyMap<String, String>(),
                        "readyJudges" to emptyList<String>(),
                        "phase" to nextPhase,
                        "assignedJudges" to emptyMap<String, String>(),
                    )
                    onAgreed(updates)
                    transaction.update(ref, updates)
                } else {
                    transaction.update(ref, "phaseSelections.$judgeUid", value)
                    transaction.update(ref, "readyJudges", readyList)
                }
            }.await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal memilih")
        }
    }

    suspend fun setGroupReady(competitionId: String, judgeUid: String, group: String): AppResult<Unit> =
        voteAndAdvance(competitionId, judgeUid, group, "cabang_selection") { it["activeGroup"] = group }

    suspend fun setCabangReady(competitionId: String, judgeUid: String, cabangId: String): AppResult<Unit> =
        voteAndAdvance(competitionId, judgeUid, cabangId, "session_selection") { it["activeCabangId"] = cabangId }

    suspend fun setSessionReady(competitionId: String, judgeUid: String, roundId: String): AppResult<Unit> =
        voteAndAdvance(competitionId, judgeUid, roundId, "participant_selection") {
            it["activeJudgingSessionId"] = roundId
        }

    suspend fun claimParticipant(
        competitionId: String,
        judgeUid: String,
        participantId: String,
    ): AppResult<Unit> {
        return try {
            firestore.runTransaction { transaction ->
                val ref = sessionRef(competitionId)
                val dto = transaction.get(ref).toObject(SessionDto::class.java) ?: return@runTransaction

                val assigned = dto.assignedJudges.toMutableMap()
                if (assigned.values.contains(participantId) && assigned[judgeUid] != participantId) {
                    throw Exception("Peserta ini sudah dipilih juri lain")
                }

                val readyList = dto.readyJudges.toMutableList()
                if (!readyList.contains(judgeUid)) {
                    readyList.add(judgeUid)
                }

                assigned[judgeUid] = participantId
                val allAssigned = assigned.size >= TOTAL_JUDGES

                if (allAssigned) {
                    val updates = mutableMapOf(
                        "phase" to "scoring",
                        "readyJudges" to emptyList<String>(),
                        "phaseSelections" to emptyMap<String, String>(),
                        "confirmedAssignments" to assigned
                    )
                    transaction.update(ref, updates)
                    transaction.update(ref, "assignedJudges.$judgeUid", participantId)
                } else {
                    transaction.update(ref, "assignedJudges.$judgeUid", participantId)
                    transaction.update(ref, "readyJudges", readyList)
                }
            }.await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal memilih peserta")
        }
    }

    suspend fun setMovementReady(competitionId: String, judgeUid: String): AppResult<Unit> {
        return try {
            sessionRef(competitionId).update("readyJudges", FieldValue.arrayUnion(judgeUid)).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal set ready")
        }
    }

    suspend fun nextMovement(competitionId: String, movementId: String, movementIndex: Int): AppResult<Unit> {
        return try {
            sessionRef(competitionId).update(
                mapOf(
                    "currentMovementIndex" to movementIndex,
                    "currentMovementId" to movementId,
                    "phase" to "scoring",
                    "readyJudges" to emptyList<String>(),
                )
            ).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal lanjut gerakan")
        }
    }

    suspend fun resetScoringCounter(competitionId: String): AppResult<Unit> {
        return try {
            sessionRef(competitionId).update("scoredJudgesCountPerMovement", emptyMap<String, Int>()).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal reset scoring counter")
        }
    }

    suspend fun completeAndCascade(
        competitionId: String,
        group: String,
        cabangId: String,
        roundId: String,
        allRoundIdsInCabang: List<String>,
        allCabangIds: List<String>,
    ): AppResult<Unit> {
        return try {
            firestore.runTransaction { transaction ->
                val ref = sessionRef(competitionId)
                val snapshot = transaction.get(ref)
                val dto = snapshot.toObject(SessionDto::class.java) ?: return@runTransaction

                // ===== INCREMENT COUNTER =====
                val newScoredMap = dto.scoredJudgesCountPerMovement.toMutableMap()
                val currentCount = (newScoredMap[roundId] ?: 0) + 1
                newScoredMap[roundId] = currentCount

                // ===== UPDATE ROUNDS =====
                val newRoundsMapByGroup = dto.completedRoundsByCabangGroup.toMutableMap()
                val groupMap = (newRoundsMapByGroup[group] ?: emptyMap()).toMutableMap()
                val roundsList = (groupMap[cabangId] ?: emptyList()).toMutableList()
                if (!roundsList.contains(roundId)) roundsList.add(roundId)
                groupMap[cabangId] = roundsList.distinct()
                newRoundsMapByGroup[group] = groupMap

                // ===== BASE UPDATES (WAJIB DI-INCLUDE) =====
                val updates = mutableMapOf<String, Any>(
                    "scoredJudgesCountPerMovement" to newScoredMap,
                    "completedRoundsByCabangGroup" to newRoundsMapByGroup
                )

                android.util.Log.d(
                    "CASCADE_DEBUG",
                    "Judge Progress: Round=$roundId, Count=$currentCount/$TOTAL_JUDGES"
                )

                // ===== JIKA belum kuorum =====
                if (currentCount < TOTAL_JUDGES) {
                    android.util.Log.d("CASCADE_DEBUG", "Quorum not reached. Updating counter to Firestore.")
                    transaction.update(ref, updates)  // ← UPDATE COUNTER!
                    return@runTransaction
                }

                // =========================================================
                // ✅ KUORUM TERCAPAI - CASCADE LOGIC
                // =========================================================
                android.util.Log.d("CASCADE_DEBUG", "QUORUM REACHED ($currentCount/$TOTAL_JUDGES)! Cascade executing.")

                // Bersihkan context
                updates["phaseSelections"] = emptyMap<String, String>()
                updates["assignedJudges"] = emptyMap<String, String>()
                updates["readyJudges"] = emptyList<String>()
                updates["currentMovementIndex"] = 0
                updates["currentMovementId"] = ""

                val allRoundsDone = allRoundIdsInCabang.isNotEmpty() &&
                        allRoundIdsInCabang.all { it in roundsList }

                if (!allRoundsDone) {
                    updates["phase"] = "session_selection"
                    updates["activeJudgingSessionId"] = ""
                } else {
                    val rawCabangMap = dto.completedCabangByGroup.toMutableMap()
                    val cabangList = (rawCabangMap[group] ?: emptyList()).toMutableList()
                    if (!cabangList.contains(cabangId)) cabangList.add(cabangId)
                    rawCabangMap[group] = cabangList.distinct()
                    updates["completedCabangByGroup"] = rawCabangMap

                    val allCabangDone = allCabangIds.isNotEmpty() &&
                            allCabangIds.all { it in cabangList }

                    if (!allCabangDone) {
                        updates["phase"] = "cabang_selection"
                        updates["activeCabangId"] = ""
                        updates["activeJudgingSessionId"] = ""
                    } else {
                        updates["completedGroups"] = (dto.completedGroups + group).distinct()
                        updates["phase"] = "group_selection"
                        updates["activeGroup"] = ""
                        updates["activeCabangId"] = ""
                        updates["activeJudgingSessionId"] = ""
                    }
                }

                transaction.update(ref, updates)
            }.await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("CASCADE_ERROR", "Transaction failed: ${e.message}")
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal")
        }
    }
}
