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

    override suspend fun claimParticipant(
        competitionId: String,
        judgeUid: String,
        participantId: String
    ) =
        dataSource.claimParticipant(competitionId, judgeUid, participantId)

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
