package com.sarah.data.repository

import com.sarah.data.source.FirebaseParticipantDataSource
import com.sarah.domain.model.Participant
import com.sarah.domain.model.ParticipantResult
import com.sarah.domain.model.Score
import com.sarah.domain.repository.ParticipantRepository
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ParticipantRepositoryImpl @Inject constructor(
    private val dataSource: FirebaseParticipantDataSource,
) : ParticipantRepository {

    override fun observeParticipants(competitionId: String): Flow<List<Participant>> =
        dataSource.observeParticipants(competitionId)

    override fun observeParticipantsByGroup(
        competitionId: String,
        group: String,
    ): Flow<List<Participant>> =
        dataSource.observeParticipantsByGroup(competitionId, group)

    override suspend fun addParticipant(
        competitionId: String,
        name: String,
        group: String,
        order: Int,
    ): AppResult<String> = dataSource.addParticipant(competitionId, name, group, order)

    override suspend fun updatePresence(
        competitionId: String,
        participantId: String,
        isPresent: Boolean,
    ): AppResult<String> = dataSource.updatePresence(competitionId, participantId, isPresent)

    override suspend fun submitScore(
        competitionId: String,
        participantId: String,
        score: Score,
    ): AppResult<String> = dataSource.submitScore(competitionId, participantId, score)

    override fun observeScores(
        competitionId: String,
        participantId: String,
    ): Flow<List<Score>> = dataSource.observeScores(competitionId, participantId)

    override fun observeResults(competitionId: String): Flow<List<ParticipantResult>> =
        dataSource.observeResults(competitionId)
}