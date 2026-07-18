package com.sarah.data.source

import com.google.firebase.firestore.FirebaseFirestore
import com.sarah.data.mapper.toDomain
import com.sarah.data.model.CompetitionDto
import com.sarah.data.model.JudgingSessionDto
import com.sarah.data.model.MovementDto
import com.sarah.domain.model.Competition
import com.sarah.domain.model.JudgingSession
import com.sarah.domain.model.Movement
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

private const val COLLECTION_COMPETITIONS = "competitions"
private const val COLLECTION_JUDGING_SESSIONS = "judgingSessions"
private const val COLLECTION_MOVEMENTS = "movements"

@Singleton
class FirebaseCompetitionDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    fun observeActiveCompetition(): Flow<Competition?> = callbackFlow {
        val listener = firestore.collection(COLLECTION_COMPETITIONS)
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val competition = snapshot?.documents
                    ?.firstOrNull()
                    ?.toObject(CompetitionDto::class.java)
                    ?.toDomain()
                trySend(competition)
            }
        awaitClose { listener.remove() }
    }

    fun observeJudgingSessions(competitionId: String): Flow<List<JudgingSession>> = callbackFlow {
        val listener = firestore
            .collection(COLLECTION_COMPETITIONS)
            .document(competitionId)
            .collection(COLLECTION_JUDGING_SESSIONS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val sessions = snapshot?.documents
                    ?.mapNotNull { doc -> doc.toObject(JudgingSessionDto::class.java)?.toDomain(doc.id) }
                    ?.sortedBy { it.order }
                    ?: emptyList()
                trySend(sessions)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addJudgingSession(
        competitionId: String,
        name: String,
        order: Int,
    ): AppResult<String> {
        return try {
            val dto = JudgingSessionDto(name = name, order = order)
            firestore
                .collection(COLLECTION_COMPETITIONS)
                .document(competitionId)
                .collection(COLLECTION_JUDGING_SESSIONS)
                .add(dto)
                .await()
            AppResult.Success(data = "Berhasil menambah sesi")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menambah sesi")
        }
    }

    suspend fun deleteJudgingSession(
        competitionId: String,
        judgingSessionId: String,
    ): AppResult<String> {
        return try {
            firestore
                .collection(COLLECTION_COMPETITIONS)
                .document(competitionId)
                .collection(COLLECTION_JUDGING_SESSIONS)
                .document(judgingSessionId)
                .delete()
                .await()
            AppResult.Success(data = "Berhasil menghapus sesi")
        } catch (e: Exception) {
            AppResult.Error.Remote(message = e.localizedMessage ?: "Gagal menghapus sesi")
        }
    }

    fun observeMovements(
        competitionId: String,
        judgingSessionId: String,
    ): Flow<List<Movement>> = callbackFlow {
        val listener = firestore
            .collection(COLLECTION_COMPETITIONS)
            .document(competitionId)
            .collection(COLLECTION_JUDGING_SESSIONS)
            .document(judgingSessionId)
            .collection(COLLECTION_MOVEMENTS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val movements = snapshot?.documents
                    ?.mapNotNull { it.toObject(MovementDto::class.java)?.toDomain() }
                    ?.sortedBy { it.order }
                    ?: emptyList()
                trySend(movements)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addMovement(
        competitionId: String,
        judgingSessionId: String,
        name: String,
        order: Int,
    ): AppResult<String> {
        return try {
            val dto = MovementDto(name = name, order = order)
            firestore
                .collection(COLLECTION_COMPETITIONS)
                .document(competitionId)
                .collection(COLLECTION_JUDGING_SESSIONS)
                .document(judgingSessionId)
                .collection(COLLECTION_MOVEMENTS)
                .add(dto)
                .await()
            AppResult.Success(data = "Berhasil menambah gerakan")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menambah gerakan")
        }
    }

    suspend fun deleteMovement(
        competitionId: String,
        judgingSessionId: String,
        movementId: String,
    ): AppResult<String> {
        return try {
            firestore
                .collection(COLLECTION_COMPETITIONS)
                .document(competitionId)
                .collection(COLLECTION_JUDGING_SESSIONS)
                .document(judgingSessionId)
                .collection(COLLECTION_MOVEMENTS)
                .document(movementId)
                .delete()
                .await()
            AppResult.Success(data = "Berhasil menghapus gerakan")
        } catch (e: Exception) {
            AppResult.Error.Remote(message = e.localizedMessage ?: "Gagal menghapus gerakan")
        }
    }
}