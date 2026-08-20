package com.sarah.data.source

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.sarah.data.mapper.toDomain
import com.sarah.data.model.CabangDto
import com.sarah.data.model.CompetitionDto
import com.sarah.data.model.MovementDto
import com.sarah.data.model.RoundDto
import com.sarah.domain.model.Cabang
import com.sarah.domain.model.Competition
import com.sarah.domain.model.Movement
import com.sarah.domain.model.Round
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

private const val COLLECTION_COMPETITIONS = "competitions"
private const val COLLECTION_CABANG = "cabang"
private const val COLLECTION_ROUNDS = "rounds"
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
                    trySend(null); return@addSnapshotListener
                }
                val competition = snapshot?.documents?.firstOrNull()
                    ?.toObject(CompetitionDto::class.java)?.toDomain()
                trySend(competition)
            }
        awaitClose { listener.remove() }
    }

    fun observeCabang(competitionId: String): Flow<List<Cabang>> = callbackFlow {
        val listener = firestore
            .collection(COLLECTION_COMPETITIONS).document(competitionId)
            .collection(COLLECTION_CABANG)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList()); return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc -> doc.toObject(CabangDto::class.java)?.toDomain(doc.id) }
                    ?.sortedBy { it.order } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addCabang(competitionId: String, name: String, order: Int): AppResult<String> {
        return try {
            firestore.collection(COLLECTION_COMPETITIONS).document(competitionId)
                .collection(COLLECTION_CABANG).add(CabangDto(name = name, order = order)).await()
            AppResult.Success(data = "Berhasil menambah cabang")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menambah cabang")
        }
    }

    suspend fun deleteCabang(competitionId: String, cabangId: String): AppResult<String> {
        return try {
            val cabangRef = firestore.collection(COLLECTION_COMPETITIONS).document(competitionId)
                .collection(COLLECTION_CABANG).document(cabangId)

            // 1. Ambil semua rounds di bawah cabang ini
            val roundsSnapshot = cabangRef.collection(COLLECTION_ROUNDS).get().await()
            val batch = firestore.batch()

            for (roundDoc in roundsSnapshot.documents) {
                // 2. Ambil semua movements di bawah setiap round
                val movementsSnapshot = roundDoc.reference.collection(COLLECTION_MOVEMENTS).get().await()
                for (movementDoc in movementsSnapshot.documents) {
                    // 3. Tambahkan hapus movement ke batch
                    batch.delete(movementDoc.reference)
                }
                // 4. Tambahkan hapus round ke batch
                batch.delete(roundDoc.reference)
            }

            // 5. Tambahkan hapus cabang ke batch
            batch.delete(cabangRef)

            // 6. Commit sekali, atomik — semua terhapus bersama atau tidak sama sekali
            batch.commit().await()

            AppResult.Success(data = "Berhasil menghapus cabang dan seluruh data terkait")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menghapus cabang")
        }
    }

    fun observeRounds(competitionId: String, cabangId: String): Flow<List<Round>> = callbackFlow {
        android.util.Log.d("ObserveRounds", "query path: competitions/$competitionId/cabang/$cabangId/rounds")
        val listener = firestore
            .collection(COLLECTION_COMPETITIONS).document(competitionId)
            .collection(COLLECTION_CABANG).document(cabangId)
            .collection(COLLECTION_ROUNDS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("ObserveRounds", "Firestore listener error", error)
                    close(error)
                    return@addSnapshotListener
                }

                android.util.Log.d("ObserveRounds", "snapshot size: ${snapshot?.documents?.size}")
                snapshot?.documents?.forEach { doc ->
                    android.util.Log.d("ObserveRounds", "doc ${doc.id}: ${doc.data}")
                }

                val list = snapshot?.documents
                    ?.mapNotNull { doc ->
                        try {
                            doc.toObject(RoundDto::class.java)?.toDomain(doc.id)
                        } catch (e: Exception) {
                            android.util.Log.e("ObserveRounds", "mapping failed for ${doc.id}", e)
                            null
                        }
                    }
                    ?.sortedBy { it.order } ?: emptyList()

                android.util.Log.d("ObserveRounds", "mapped rounds: $list")
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addRound(
        competitionId: String,
        cabangId: String,
        name: String,
        order: Int
    ): AppResult<String> {
        return try {
            firestore.collection(COLLECTION_COMPETITIONS).document(competitionId)
                .collection(COLLECTION_CABANG).document(cabangId)
                .collection(COLLECTION_ROUNDS).add(RoundDto(name = name, order = order)).await()
            AppResult.Success(data = "Berhasil menambah sesi")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menambah sesi")
        }
    }

    suspend fun deleteRound(
        competitionId: String,
        cabangId: String,
        roundId: String
    ): AppResult<String> {
        return try {
            val roundRef = firestore.collection(COLLECTION_COMPETITIONS).document(competitionId)
                .collection(COLLECTION_CABANG).document(cabangId)
                .collection(COLLECTION_ROUNDS).document(roundId)

            // 1. Ambil semua movements di bawah round ini
            val movementsSnapshot = roundRef.collection(COLLECTION_MOVEMENTS).get().await()
            val batch = firestore.batch()

            for (movementDoc in movementsSnapshot.documents) {
                // 2. Tambahkan hapus movement ke batch
                batch.delete(movementDoc.reference)
            }

            // 3. Tambahkan hapus round ke batch
            batch.delete(roundRef)

            // 4. Commit sekali, atomik — semua terhapus bersama atau tidak sama sekali
            batch.commit().await()

            AppResult.Success(data = "Berhasil menghapus sesi dan seluruh data terkait")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menghapus sesi")
        }
    }

    fun observeMovements(
        competitionId: String,
        cabangId: String,
        roundId: String
    ): Flow<List<Movement>> = callbackFlow {
        Log.d("MOVEMENTS_DEBUG", "Query: $competitionId / $cabangId / $roundId")

        val listener = firestore
            .collection(COLLECTION_COMPETITIONS).document(competitionId)
            .collection(COLLECTION_CABANG).document(cabangId)
            .collection(COLLECTION_ROUNDS).document(roundId)
            .collection(COLLECTION_MOVEMENTS)
            .addSnapshotListener { snapshot, error ->
                Log.d("MOVEMENTS_DEBUG", "Docs: ${snapshot?.documents?.size ?: 0}, Error: ${error?.message}")
                if (error != null) {
                    trySend(emptyList()); return@addSnapshotListener
                }
                val movements = snapshot?.documents
                    ?.mapNotNull { it.toObject(MovementDto::class.java)?.toDomain() }
                    ?.sortedBy { it.order } ?: emptyList()
                Log.d("MOVEMENTS_DEBUG", "Movements: ${movements.size}")

                trySend(movements)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addMovement(
        competitionId: String,
        cabangId: String,
        roundId: String,
        name: String,
        order: Int,
        imageBase64: String? = null,
        adminNotes: String? = null,
    ): AppResult<String> {
        return try {
            firestore.collection(COLLECTION_COMPETITIONS).document(competitionId)
                .collection(COLLECTION_CABANG).document(cabangId)
                .collection(COLLECTION_ROUNDS).document(roundId)
                .collection(COLLECTION_MOVEMENTS).add(
                    MovementDto(
                        name = name,
                        order = order,
                        imageBase64 = imageBase64,
                        adminNotes = adminNotes
                    )
                )
                .await()
            AppResult.Success(data = "Berhasil menambah gerakan")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menambah gerakan")
        }
    }

    suspend fun deleteMovement(
        competitionId: String,
        cabangId: String,
        roundId: String,
        movementId: String
    ): AppResult<String> {
        return try {
            firestore.collection(COLLECTION_COMPETITIONS).document(competitionId)
                .collection(COLLECTION_CABANG).document(cabangId)
                .collection(COLLECTION_ROUNDS).document(roundId)
                .collection(COLLECTION_MOVEMENTS).document(movementId).delete().await()
            AppResult.Success(data = "Berhasil menghapus gerakan")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menghapus gerakan")
        }
    }

    suspend fun updateMovement(
        competitionId: String,
        cabangId: String,
        roundId: String,
        movement: Movement
    ): AppResult<String> {
        return try {
            firestore.collection(COLLECTION_COMPETITIONS).document(competitionId)
                .collection(COLLECTION_CABANG).document(cabangId)
                .collection(COLLECTION_ROUNDS).document(roundId)
                .collection(COLLECTION_MOVEMENTS).document(movement.id).set(
                    MovementDto(
                        id = movement.id,
                        name = movement.name,
                        order = movement.order,
                        imageBase64 = movement.imageBase64,
                        adminNotes = movement.adminNotes
                    )
                ).await()
            AppResult.Success(data = "Berhasil memperbarui gerakan")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal memperbarui gerakan")
        }
    }
}