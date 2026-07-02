package com.sarah.data.source

import com.google.firebase.firestore.FirebaseFirestore
import com.sarah.data.mapper.toDomain
import com.sarah.data.model.CompetitionDto
import com.sarah.data.model.MovementDto
import com.sarah.domain.model.Competition
import com.sarah.domain.model.Movement
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

private const val COLLECTION_COMPETITIONS = "competitions"
private const val COLLECTION_MOVEMENTS    = "movements"

@Singleton
class FirebaseCompetitionDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    fun observeActiveCompetition(): Flow<Competition?> = callbackFlow {
        val listener = firestore.collection(COLLECTION_COMPETITIONS)
            .whereEqualTo("isActive", true)
            .limit(1)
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

    fun observeMovements(competitionId: String): Flow<List<Movement>> = callbackFlow {
        val listener = firestore
            .collection(COLLECTION_COMPETITIONS)
            .document(competitionId)
            .collection(COLLECTION_MOVEMENTS)
            .orderBy("order")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val movements = snapshot?.documents
                    ?.mapNotNull { it.toObject(MovementDto::class.java)?.toDomain() }
                    ?: emptyList()
                trySend(movements)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addMovement(
        competitionId : String,
        name          : String,
        order         : Int,
    ): AppResult<String> {
        return try {
            val dto = MovementDto(name = name, order = order)
            firestore
                .collection(COLLECTION_COMPETITIONS)
                .document(competitionId)
                .collection(COLLECTION_MOVEMENTS)
                .add(dto)
                .await()
            AppResult.Success(data = "Berhasil menambah gerakan")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menambah gerakan")
        }
    }

    suspend fun deleteMovement(
        competitionId : String,
        movementId    : String,
    ): AppResult<String> {
        return try {
            firestore
                .collection(COLLECTION_COMPETITIONS)
                .document(competitionId)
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