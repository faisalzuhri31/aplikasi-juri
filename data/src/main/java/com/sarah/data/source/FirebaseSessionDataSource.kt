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

                // ✅ PENTING: Track readyJudges
                val readyList = (dto.readyJudges ?: emptyList()).toMutableList()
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

                // ✅ Track readyJudges
                val readyList = (dto.readyJudges ?: emptyList()).toMutableList()
                if (!readyList.contains(judgeUid)) {
                    readyList.add(judgeUid)
                }

                assigned[judgeUid] = participantId

                // ✅ PENTING: allAssigned true jika SEMUA juri sudah memilih (masing-masing 1 peserta berbeda)
                val allAssigned = assigned.size >= TOTAL_JUDGES

                if (allAssigned) {
                    val updates = mutableMapOf(
                        "phase" to "scoring",
                        "readyJudges" to emptyList<String>(),
                    )
                    // PENTING: Jangan reset assignedJudges di sini agar juri tahu peserta mana yang sedang dinilai
                    // assignedJudges akan di-reset saat cascade di completeAndCascade
                    transaction.update(ref, updates)
                    transaction.update(ref, "assignedJudges.$judgeUid", participantId)
                } else {
                    // Hanya update entry juri ini (dot-notation)
                    transaction.update(ref, "assignedJudges.$judgeUid", participantId)
                    // Update readyJudges untuk tracking counter UI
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

    /**
     * Dipanggil setelah gerakan TERAKHIR di sesi (round) tuntas dinilai semua juri.
     * Melakukan cascade: round -> cabang -> group, sesuai yang mana yang masih tersisa.
     */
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
                val dto = transaction.get(ref).toObject(SessionDto::class.java) ?: return@runTransaction

                val roundsForThis = (dto.completedRoundsByCabangGroup[group]?.get(cabangId) ?: emptyList()) + roundId
                val roundsMapForGroup = (dto.completedRoundsByCabangGroup[group] ?: emptyMap()).toMutableMap()
                roundsMapForGroup[cabangId] = roundsForThis.distinct()
                val newRoundsByCabangGroup = dto.completedRoundsByCabangGroup.toMutableMap()
                newRoundsByCabangGroup[group] = roundsMapForGroup

                val baseUpdates = mutableMapOf<String, Any>(
                    "completedRoundsByCabangGroup" to newRoundsByCabangGroup,
                    "phaseSelections" to emptyMap<String, String>(),
                    "assignedJudges" to emptyMap<String, String>(),
                    "readyJudges" to emptyList<String>(),
                    "currentMovementIndex" to 0,
                    "currentMovementId" to "",
                )

                val allRoundsDone = allRoundIdsInCabang.isNotEmpty() &&
                        allRoundIdsInCabang.all { it in roundsForThis }

                if (!allRoundsDone) {
                    baseUpdates["phase"] = "session_selection"
                    baseUpdates["activeJudgingSessionId"] = ""
                    transaction.update(ref, baseUpdates)
                    return@runTransaction
                }

                val cabangForGroup = (dto.completedCabangByGroup[group] ?: emptyList()) + cabangId
                val newCabangByGroup = dto.completedCabangByGroup.toMutableMap()
                newCabangByGroup[group] = cabangForGroup.distinct()
                baseUpdates["completedCabangByGroup"] = newCabangByGroup

                val allCabangDone = allCabangIds.isNotEmpty() && allCabangIds.all { it in cabangForGroup }

                if (!allCabangDone) {
                    baseUpdates["phase"] = "cabang_selection"
                    baseUpdates["activeCabangId"] = ""
                    baseUpdates["activeJudgingSessionId"] = ""
                    transaction.update(ref, baseUpdates)
                    return@runTransaction
                }

                val newCompletedGroups = (dto.completedGroups + group).distinct()
                baseUpdates["completedGroups"] = newCompletedGroups
                baseUpdates["phase"] = "group_selection"
                baseUpdates["activeGroup"] = ""
                baseUpdates["activeCabangId"] = ""
                baseUpdates["activeJudgingSessionId"] = ""
                transaction.update(ref, baseUpdates)
            }.await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menyelesaikan penilaian")
        }
    }
}