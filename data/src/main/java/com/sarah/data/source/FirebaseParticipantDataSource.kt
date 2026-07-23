package com.sarah.data.source

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.sarah.data.mapper.documentIdFor
import com.sarah.data.mapper.toDomain
import com.sarah.data.mapper.toDto
import com.sarah.data.model.ParticipantDto
import com.sarah.data.model.ScoreDto
import com.sarah.domain.model.Participant
import com.sarah.domain.model.ParticipantResult
import com.sarah.domain.model.Score
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

private const val COLLECTION_COMPETITIONS = "competitions"
private const val COLLECTION_PARTICIPANTS = "participants"
private const val COLLECTION_SCORES = "scores"

@Singleton
class FirebaseParticipantDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    fun observeParticipants(competitionId: String): Flow<List<Participant>> = callbackFlow {
        val listener = firestore
            .collection(COLLECTION_COMPETITIONS)
            .document(competitionId)
            .collection(COLLECTION_PARTICIPANTS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val participants = snapshot?.documents
                    ?.mapNotNull { it.toObject(ParticipantDto::class.java)?.toDomain() }
                    ?.sortedBy { it.order }
                    ?: emptyList()
                trySend(participants)
            }
        awaitClose { listener.remove() }
    }

    fun observeParticipantsByGroup(
        competitionId: String,
        group: String,
    ): Flow<List<Participant>> = callbackFlow {
        val listener = firestore
            .collection(COLLECTION_COMPETITIONS)
            .document(competitionId)
            .collection(COLLECTION_PARTICIPANTS)
            .whereEqualTo("group", group)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val participants = snapshot?.documents
                    ?.mapNotNull { it.toObject(ParticipantDto::class.java)?.toDomain() }
                    ?.sortedBy { it.order }
                    ?: emptyList()
                trySend(participants)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addParticipant(
        competitionId: String,
        name: String,
        group: String,
        order: Int,
    ): AppResult<String> {
        return try {
            val dto = ParticipantDto(
                name = name,
                group = group,
                order = order,
                createdAt = Date(),
            )
            firestore
                .collection(COLLECTION_COMPETITIONS)
                .document(competitionId)
                .collection(COLLECTION_PARTICIPANTS)
                .add(dto)
                .await()
            AppResult.Success(data = "Berhasil menambah peserta")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menambah peserta")
        }
    }

    suspend fun updatePresence(
        competitionId: String,
        participantId: String,
        isPresent: Boolean,
    ): AppResult<String> {
        return try {
            firestore
                .collection(COLLECTION_COMPETITIONS)
                .document(competitionId)
                .collection(COLLECTION_PARTICIPANTS)
                .document(participantId)
                .update("isPresent", isPresent)
                .await()
            AppResult.Success(data = "Berhasil update kehadiran")
        } catch (e: Exception) {
            AppResult.Error.Remote(message = e.localizedMessage ?: "Gagal update kehadiran")
        }
    }

    suspend fun submitScore(
        competitionId: String,
        participantId: String,
        score: Score,
    ): AppResult<String> {
        return try {
            val scoreDto = score.toDto().copy(
                isSubmitted = true,
                submittedAt = Date(),
            )

            val participantRef = firestore
                .collection(COLLECTION_COMPETITIONS)
                .document(competitionId)
                .collection(COLLECTION_PARTICIPANTS)
                .document(participantId)

            val scoreRef = participantRef
                .collection(COLLECTION_SCORES)
                .document(documentIdFor(score.judgeId, score.sessionId))

            // TODO: remove debug log
            android.util.Log.d("FLOW_DEBUG", "submitScore dipanggil. participantRef.path=${participantRef.path}")
            android.util.Log.d("FLOW_DEBUG", "scoreRef.path=${scoreRef.path}")
            android.util.Log.d("FLOW_DEBUG", "scoreDto lengkap: $scoreDto")
            android.util.Log.d("FLOW_DEBUG", "uid saat submit: ${com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid}")

            try {
                firestore.runBatch { batch ->
                    batch.set(scoreRef, scoreDto)
                    batch.update(participantRef, "scoredJudgeCount", FieldValue.increment(1))
                }.await()
                android.util.Log.d("FLOW_DEBUG", "Batch submitScore SUKSES")
            } catch (e: Exception) {
                android.util.Log.e("FLOW_DEBUG", "Batch submitScore GAGAL", e)
                throw e
            }

            AppResult.Success(data = "Berhasil submit nilai")
        } catch (e: Exception) {
            AppResult.Error.Remote(message = e.localizedMessage ?: "Gagal submit nilai")
        }
    }

    suspend fun saveScoreProgress(
        competitionId: String,
        participantId: String,
        score: Score,
    ): AppResult<Unit> {
        return try {
            val scoreDto = score.toDto()
            val scoreRef = firestore
                .collection(COLLECTION_COMPETITIONS)
                .document(competitionId)
                .collection(COLLECTION_PARTICIPANTS)
                .document(participantId)
                .collection(COLLECTION_SCORES)
                .document(documentIdFor(score.judgeId, score.sessionId))

            scoreRef.set(scoreDto).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error.Remote(message = e.localizedMessage ?: "Gagal menyimpan progres")
        }
    }

    fun observeMySubmittedScores(judgeId: String): Flow<List<Score>> = callbackFlow {
        val listener = firestore.collectionGroup(COLLECTION_SCORES)
            .whereEqualTo("judgeId", judgeId)
            .whereEqualTo("isSubmitted", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val scores = snapshot?.documents
                    ?.mapNotNull { it.toObject(ScoreDto::class.java)?.toDomain() }
                    ?: emptyList()
                trySend(scores)
            }
        awaitClose { listener.remove() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllScoresForCompetition(competitionId: String): Flow<List<Score>> = 
        observeParticipants(competitionId).flatMapLatest { participants ->
            if (participants.isEmpty()) return@flatMapLatest flowOf(emptyList<Score>())
            
            val flows = participants.map { participant ->
                callbackFlow {
                    val listener = firestore
                        .collection(COLLECTION_COMPETITIONS).document(competitionId)
                        .collection(COLLECTION_PARTICIPANTS).document(participant.id)
                        .collection(COLLECTION_SCORES)
                        .whereEqualTo("isSubmitted", true)
                        .addSnapshotListener { snapshot, error ->
                            if (error != null) {
                                trySend(emptyList())
                                return@addSnapshotListener
                            }
                            val scores = snapshot?.documents
                                ?.mapNotNull { it.toObject(ScoreDto::class.java)?.toDomain()?.copy(participantId = participant.id) }
                                ?: emptyList()

                            android.util.Log.d("STATS_DEBUG", "Fetched direct scores for ${participant.name}: ${scores.size}")
                            scores.forEach { 
                                android.util.Log.d("STATS_DEBUG", "  Score: sessionId=${it.sessionId}, totalError=${it.totalError}")
                            }

                            trySend(scores)
                        }
                    awaitClose { listener.remove() }
                }
            }
            
            combine(flows) { it.toList().flatten() }
        }

    fun observeMyScore(
        competitionId: String,
        participantId: String,
        judgeUid: String,
        sessionId: String,
    ): Flow<Score?> = callbackFlow {
        if (judgeUid.isBlank() || sessionId.isBlank()) {
            trySend(null)
            return@callbackFlow
        }

        val listener = firestore
            .collection(COLLECTION_COMPETITIONS)
            .document(competitionId)
            .collection(COLLECTION_PARTICIPANTS)
            .document(participantId)
            .collection(COLLECTION_SCORES)
            .document(documentIdFor(judgeUid, sessionId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val score = snapshot
                    ?.toObject(ScoreDto::class.java)
                    ?.toDomain()
                trySend(score)
            }
        awaitClose { listener.remove() }
    }

    fun observeAllScores(
        competitionId: String,
        participantId: String,
        sessionId: String,
    ): Flow<List<Score>> = callbackFlow {
        val listener = firestore
            .collection(COLLECTION_COMPETITIONS)
            .document(competitionId)
            .collection(COLLECTION_PARTICIPANTS)
            .document(participantId)
            .collection(COLLECTION_SCORES)
            .whereEqualTo("sessionId", sessionId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val scores = snapshot?.documents
                    ?.mapNotNull { it.toObject(ScoreDto::class.java)?.toDomain() }
                    ?: emptyList()
                trySend(scores)
            }
        awaitClose { listener.remove() }
    }

    fun observeResults(
        competitionId: String,
        sessionId: String = "",
    ): Flow<List<ParticipantResult>> = callbackFlow {
        val listener = firestore
            .collection(COLLECTION_COMPETITIONS)
            .document(competitionId)
            .collection(COLLECTION_PARTICIPANTS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val results = snapshot?.documents
                    ?.mapNotNull { it.toObject(ParticipantDto::class.java)?.toDomain() }
                    ?.sortedByDescending { it.scoredJudgeCount }
                    ?.mapIndexed { index, participant ->
                        ParticipantResult(
                            participant = participant,
                            scores = emptyList(),
                            sessionId = sessionId,
                            finalScore = 0.0,
                            rankInGroup = index + 1,
                        )
                    }
                    ?: emptyList()
                trySend(results)
            }
        awaitClose { listener.remove() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeGroupRanking(
        competitionId: String,
        groupId: String
    ): Flow<List<Score>> = observeParticipantsByGroup(competitionId, groupId).flatMapLatest { participants ->
        if (participants.isEmpty()) return@flatMapLatest flowOf(emptyList())
        
        val scoreFlows = participants.map { participant ->
            callbackFlow {
                val listener = firestore
                    .collection(COLLECTION_COMPETITIONS)
                    .document(competitionId)
                    .collection(COLLECTION_PARTICIPANTS)
                    .document(participant.id)
                    .collection(COLLECTION_SCORES)
                    .whereEqualTo("isSubmitted", true)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            trySend(emptyList())
                            return@addSnapshotListener
                        }
                        val scores = snapshot?.documents
                            ?.mapNotNull { it.toObject(ScoreDto::class.java)?.toDomain()?.copy(participantId = participant.id) }
                            ?: emptyList()
                        trySend(scores)
                    }
                awaitClose { listener.remove() }
            }
        }
        
        combine(scoreFlows) { it.toList().flatten() }
    }

    suspend fun deleteParticipant(
        competitionId: String,
        participantId: String
    ): AppResult<String> {
        return try {
            val participantRef = firestore.collection(COLLECTION_COMPETITIONS).document(competitionId)
                .collection(COLLECTION_PARTICIPANTS).document(participantId)

            // 1. Ambil semua scores di bawah participant ini
            val scoresSnapshot = participantRef.collection(COLLECTION_SCORES).get().await()
            val batch = firestore.batch()

            for (scoreDoc in scoresSnapshot.documents) {
                // 2. Tambahkan hapus score ke batch
                batch.delete(scoreDoc.reference)
            }

            // 3. Tambahkan hapus participant ke batch
            batch.delete(participantRef)

            // 4. Commit sekali, atomik
            batch.commit().await()

            AppResult.Success(data = "Berhasil menghapus peserta dan seluruh data terkait")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal menghapus peserta")
        }
    }
}
