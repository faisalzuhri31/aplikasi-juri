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
                val session = snapshot
                    ?.toObject(SessionDto::class.java)
                    ?.toDomain()
                trySend(session)
            }
        awaitClose { listener.remove() }
    }

    suspend fun setGroupReady(
        competitionId: String,
        judgeUid: String,
        group: String,
    ): AppResult<Unit> {
        return try {
            firestore.runTransaction { transaction ->
                val ref = sessionRef(competitionId)
                val snapshot = transaction.get(ref)
                val dto = snapshot.toObject(SessionDto::class.java)
                    ?: return@runTransaction

                val currentReady = dto.readyJudges.toMutableList()
                if (judgeUid !in currentReady) currentReady.add(judgeUid)

                val updates = mutableMapOf<String, Any>(
                    "readyJudges" to currentReady,
                    "activeGroup" to group,
                )

                if (currentReady.size >= TOTAL_JUDGES) {
                    updates["phase"] = "participant_selection"
                    updates["readyJudges"] = emptyList<String>()
                    updates["assignedJudges"] = emptyMap<String, String>()
                }

                transaction.update(ref, updates)
            }.await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal set ready")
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
                val snapshot = transaction.get(ref)
                val dto = snapshot.toObject(SessionDto::class.java)
                    ?: return@runTransaction

                val assigned = dto.assignedJudges.toMutableMap()

                // Cek apakah peserta sudah diklaim juri lain
                if (assigned.values.contains(participantId) &&
                    assigned[judgeUid] != participantId
                ) {
                    throw Exception("Peserta ini sudah dipilih juri lain")
                }

                assigned[judgeUid] = participantId
                val updates = mutableMapOf<String, Any>(
                    "assignedJudges" to assigned,
                )

                // Kalau semua juri sudah claim → mulai scoring + timer
                if (assigned.size >= TOTAL_JUDGES) {
                    updates["phase"] = "scoring"
                    updates["timerStartedAt"] = Date()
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
                    "timerStartedAt" to Date(),
                    "phase" to "scoring",
                    "readyJudges" to emptyList<String>(),
                )
            ).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal lanjut gerakan")
        }
    }

    suspend fun resetSession(competitionId: String): AppResult<Unit> {
        return try {
            sessionRef(competitionId).update(
                mapOf(
                    "phase" to "group_selection",
                    "activeGroup" to "",
                    "currentMovementIndex" to 0,
                    "currentMovementId" to "",
                    "readyJudges" to emptyList<String>(),
                    "assignedJudges" to emptyMap<String, String>(),
                )
            ).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal reset sesi")
        }
    }
}