package com.sarah.data.source

import com.google.firebase.firestore.FirebaseFirestore
import com.sarah.data.mapper.toDomain
import com.sarah.data.model.SessionDto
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

                assigned[judgeUid] = participantId
                transaction.update(ref, "assignedJudges.$judgeUid", participantId)
            }.await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal memilih peserta")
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

                val updates = mutableMapOf<String, Any>(
                    "scoredJudgesCountPerMovement" to newScoredMap,
                    "completedRoundsByCabangGroup" to newRoundsMapByGroup
                )

                transaction.update(ref, updates)
            }.await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("CASCADE_ERROR", "Transaction failed: ${e.message}")
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal")
        }
    }
}
