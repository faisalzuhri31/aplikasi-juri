package com.sarah.data.repository

import com.sarah.data.source.FirebaseSessionDataSource
import com.sarah.domain.model.Session
import com.sarah.domain.repository.SessionRepository
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val dataSource: FirebaseSessionDataSource,
) : SessionRepository {

    override fun observeSession(competitionId: String): Flow<Session?> =
        dataSource.observeSession(competitionId)

    override suspend fun setSessionReady(
        competitionId: String,
        judgeUid: String,
        judgingSessionId: String,
    ): AppResult<Unit> = dataSource.setSessionReady(competitionId, judgeUid, judgingSessionId)

    override suspend fun setGroupReady(
        competitionId: String,
        judgeUid: String,
        group: String,
    ): AppResult<Unit> = dataSource.setGroupReady(competitionId, judgeUid, group)

    override suspend fun claimParticipant(
        competitionId: String,
        judgeUid: String,
        participantId: String,
    ): AppResult<Unit> = dataSource.claimParticipant(competitionId, judgeUid, participantId)

    override suspend fun setMovementReady(
        competitionId: String,
        judgeUid: String,
    ): AppResult<Unit> = dataSource.setMovementReady(competitionId, judgeUid)

    override suspend fun nextMovement(
        competitionId: String,
        movementId: String,
        movementIndex: Int,
    ): AppResult<Unit> = dataSource.nextMovement(competitionId, movementId, movementIndex)

    override suspend fun completeGroupAndAdvance(
        competitionId: String,
        allGroups: List<String>,
    ): AppResult<Unit> = dataSource.completeGroupAndAdvance(competitionId, allGroups)
}