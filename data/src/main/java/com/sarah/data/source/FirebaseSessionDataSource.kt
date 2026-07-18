package com.sarah.data.source

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.sarah.data.mapper.toDomain
import com.sarah.data.model.SessionDto
import com.sarah.domain.model.Session
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

private const val COLLECTION_COMPETITIONS = "competitions"
private const val COLLECTION_SESSION = "session"
private const val SESSION_DOC = "current"
private const val TOTAL_JUDGES = 5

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
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject(SessionDto::class.java)?.toDomain())
            }
        awaitClose { listener.remove() }
    }

    suspend fun setSessionReady(
        competitionId: String,
        judgeUid: String,
        judgingSessionId: String,
    ): AppResult<Unit> {
        return try {
            firestore.runTransaction { transaction ->
                val ref = sessionRef(competitionId)
                val dto = transaction.get(ref).toObject(SessionDto::class.java)
                    ?: return@runTransaction

                val selections = dto.phaseSelections.toMutableMap()
                selections[judgeUid] = judgingSessionId

                val allAgree = selections.size >= TOTAL_JUDGES &&
                        selections.values.distinct().size == 1

                val updates = if (allAgree) {
                    mapOf(
                        "phaseSelections" to emptyMap<String, String>(),
                        "activeJudgingSessionId" to judgingSessionId,
                        "phase" to "group_selection",
                    )
                } else {
                    mapOf("phaseSelections" to selections)
                }

                transaction.update(ref, updates)
            }.await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal memilih sesi")
        }
    }

    suspend fun setGroupReady(
        competitionId: String,
        judgeUid: String,
        group: String,
    ): AppResult<Unit> {
        return try {
            firestore.runTransaction { transaction ->
                val ref = sessionRef(competitionId)
                val dto = transaction.get(ref).toObject(SessionDto::class.java)
                    ?: return@runTransaction

                val selections = dto.phaseSelections.toMutableMap()
                selections[judgeUid] = group

                val allAgree = selections.size >= TOTAL_JUDGES &&
                        selections.values.distinct().size == 1

                val updates = if (allAgree) {
                    mapOf(
                        "phaseSelections" to emptyMap<String, String>(),
                        "activeGroup" to group,
                        "phase" to "participant_selection",
                        "assignedJudges" to emptyMap<String, String>(),
                        "readyJudges" to emptyList<String>(),
                    )
                } else {
                    mapOf("phaseSelections" to selections)
                }

                transaction.update(ref, updates)
            }.await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal memilih kelompok")
        }
    }

    suspend fun claimParticipant(
        competitionId: String,
        judgeUid: String,
        participantId: String,
    ): AppResult<Unit> {
        return try {
            firestore.runTransaction { transaction ->
                val ref = sessionRef(competitionId)
                val dto = transaction.get(ref).toObject(SessionDto::class.java)
                    ?: return@runTransaction

                val assigned = dto.assignedJudges.toMutableMap()

                if (assigned.values.contains(participantId) &&
                    assigned[judgeUid] != participantId
                ) {
                    throw Exception("Peserta ini sudah dipilih juri lain")
                }

                assigned[judgeUid] = participantId
                val updates = mutableMapOf<String, Any>("assignedJudges" to assigned)

                if (assigned.size >= TOTAL_JUDGES) {
                    updates["phase"] = "scoring"
                    updates["readyJudges"] = emptyList<String>()
                }

                transaction.update(ref, updates)
            }.await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal memilih peserta")
        }
    }

    suspend fun setMovementReady(
        competitionId: String,
        judgeUid: String,
    ): AppResult<Unit> {
        return try {
            sessionRef(competitionId).update(
                "readyJudges", FieldValue.arrayUnion(judgeUid)
            ).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal set ready")
        }
    }

    suspend fun nextMovement(
        competitionId: String,
        movementId: String,
        movementIndex: Int,
    ): AppResult<Unit> {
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

    suspend fun completeGroupAndAdvance(
        competitionId: String,
        allGroups: List<String>,
    ): AppResult<Unit> {
        return try {
            firestore.runTransaction { transaction ->
                val ref = sessionRef(competitionId)
                val dto = transaction.get(ref).toObject(SessionDto::class.java)
                    ?: return@runTransaction

                val completedGroups = (dto.completedGroupsInActiveSession + dto.activeGroup).distinct()
                val allGroupsDone = allGroups.isNotEmpty() && allGroups.all { it in completedGroups }

                val updates = if (allGroupsDone) {
                    val completedSessions = (dto.completedJudgingSessionIds + dto.activeJudgingSessionId).distinct()
                    mapOf(
                        "phase" to "session_selection",
                        "activeJudgingSessionId" to "",
                        "activeGroup" to "",
                        "completedGroupsInActiveSession" to emptyList<String>(),
                        "completedJudgingSessionIds" to completedSessions,
                        "phaseSelections" to emptyMap<String, String>(),
                        "assignedJudges" to emptyMap<String, String>(),
                        "readyJudges" to emptyList<String>(),
                        "currentMovementIndex" to 0,
                        "currentMovementId" to "",
                    )
                } else {
                    mapOf(
                        "phase" to "group_selection",
                        "activeGroup" to "",
                        "completedGroupsInActiveSession" to completedGroups,
                        "phaseSelections" to emptyMap<String, String>(),
                        "assignedJudges" to emptyMap<String, String>(),
                        "readyJudges" to emptyList<String>(),
                        "currentMovementIndex" to 0,
                        "currentMovementId" to "",
                    )
                }

                transaction.update(ref, updates)
            }.await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menyelesaikan kelompok")
        }
    }
}