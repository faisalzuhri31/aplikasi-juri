package com.sarah.data.source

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
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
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

            val existingScores = participantRef
                .collection(COLLECTION_SCORES)
                .whereEqualTo("sessionId", score.sessionId)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(ScoreDto::class.java) }
                .filter { it.judgeId != score.judgeId && it.isSubmitted }
                .map { it.totalError }
                .toMutableList()
                .also { it.add(score.totalError) }

            val finalScore = calculateFinalScore(existingScores)
            val scoredCount = existingScores.size

            firestore.runBatch { batch ->
                batch.set(scoreRef, scoreDto)
                batch.update(
                    participantRef,
                    mapOf(
                        "sessionResults.${score.sessionId}" to mapOf(
                            "finalScore" to finalScore,
                            "scoredJudgeCount" to scoredCount,
                        )
                    )
                )
            }.await()

            AppResult.Success(data = "Berhasil submit nilai")
        } catch (e: Exception) {
            AppResult.Error.Remote(message = e.localizedMessage ?: "Gagal submit nilai")
        }
    }

    private fun calculateFinalScore(errors: List<Int>): Double {
        if (errors.isEmpty()) return 0.0
        if (errors.size <= 2) return errors.average()

        val sorted = errors.sorted()
        val trimmed = sorted.drop(1).dropLast(1)
        return trimmed.average()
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
        sessionId: String = "",   // "" = overall (semua sesi digabung)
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
                    ?.map { participant ->
                        val finalScore = if (sessionId.isBlank()) {
                            participant.overallFinalScore
                        } else {
                            participant.sessionResults[sessionId]?.finalScore ?: 0.0
                        }
                        participant to finalScore
                    }
                    ?.sortedByDescending { it.second }
                    ?.mapIndexed { index, (participant, finalScore) ->
                        ParticipantResult(
                            participant = participant,
                            scores = emptyList(),
                            sessionId = sessionId,
                            finalScore = finalScore,
                            rankInGroup = index + 1,
                        )
                    }
                    ?: emptyList()
                trySend(results)
            }
        awaitClose { listener.remove() }
    }
}