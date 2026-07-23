package com.sarah.domain.repository

import com.sarah.domain.model.Participant
import com.sarah.domain.model.ParticipantResult
import com.sarah.domain.model.Score
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow

interface ParticipantRepository {
    fun observeParticipants(competitionId: String): Flow<List<Participant>>

    fun observeParticipantsByGroup(
        competitionId: String,
        group: String,
    ): Flow<List<Participant>>

    suspend fun addParticipant(
        competitionId: String,
        name: String,
        group: String,
        order: Int,
    ): AppResult<String>

    suspend fun updatePresence(
        competitionId: String,
        participantId: String,
        isPresent: Boolean,
    ): AppResult<String>

    suspend fun submitScore(
        competitionId: String,
        participantId: String,
        score: Score,
    ): AppResult<String>

    suspend fun saveScoreProgress(
        competitionId: String,
        participantId: String,
        score: Score,
    ): AppResult<Unit>

    fun observeMySubmittedScores(judgeId: String): Flow<List<Score>>

    fun observeAllScoresForCompetition(competitionId: String): Flow<List<Score>>

    fun observeMyScore(
        competitionId: String,
        participantId: String,
        judgeUid: String,
        sessionId: String,
    ): Flow<Score?>

    fun observeAllScores(
        competitionId: String,
        participantId: String,
        sessionId: String,
    ): Flow<List<Score>>

    fun observeResults(competitionId: String, sessionId: String = ""): Flow<List<ParticipantResult>>

    suspend fun deleteParticipant(
        competitionId: String,
        participantId: String
    ): AppResult<String>
}