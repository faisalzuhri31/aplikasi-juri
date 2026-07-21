package com.sarah.data.repository

import com.sarah.data.source.FirebaseSessionDataSource
import com.sarah.domain.repository.SessionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val dataSource: FirebaseSessionDataSource,
) : SessionRepository {
    override fun observeSession(competitionId: String) = dataSource.observeSession(competitionId)
    override suspend fun setGroupReady(competitionId: String, judgeUid: String, group: String) =
        dataSource.setGroupReady(competitionId, judgeUid, group)

    override suspend fun setCabangReady(competitionId: String, judgeUid: String, cabangId: String) =
        dataSource.setCabangReady(competitionId, judgeUid, cabangId)

    override suspend fun setSessionReady(competitionId: String, judgeUid: String, roundId: String) =
        dataSource.setSessionReady(competitionId, judgeUid, roundId)

    override suspend fun claimParticipant(
        competitionId: String,
        judgeUid: String,
        participantId: String
    ) =
        dataSource.claimParticipant(competitionId, judgeUid, participantId)

    override suspend fun setMovementReady(competitionId: String, judgeUid: String) =
        dataSource.setMovementReady(competitionId, judgeUid)

    override suspend fun nextMovement(
        competitionId: String,
        movementId: String,
        movementIndex: Int
    ) =
        dataSource.nextMovement(competitionId, movementId, movementIndex)

    override suspend fun resetScoringCounter(competitionId: String) =
        dataSource.resetScoringCounter(competitionId)

    override suspend fun completeAndCascade(
        competitionId: String, group: String, cabangId: String, roundId: String,
        allRoundIdsInCabang: List<String>, allCabangIds: List<String>,
    ) = dataSource.completeAndCascade(
        competitionId,
        group,
        cabangId,
        roundId,
        allRoundIdsInCabang,
        allCabangIds
    )
}