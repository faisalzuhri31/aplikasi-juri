package com.sarah.domain.usecase

import com.sarah.domain.model.*
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateStatisticsUseCaseTest {

    private val calculateStatistics = CalculateStatisticsUseCase()

    private val participant1 = Participant(id = "p1", name = "Peserta 1", group = "Grup A")
    private val participant2 = Participant(id = "p2", name = "Peserta 2", group = "Grup A")
    private val participant3 = Participant(id = "p3", name = "Peserta 3", group = "Grup A")
    
    private val cabang1 = Cabang(id = "c1", name = "Lantai", order = 1)
    private val round1 = Round(id = "r1", name = "Ronde 1", order = 1)

    @Test
    fun `calculateRoundScore - drops highest and lowest and averages middle 3`() {
        val scores = listOf(
            createScore("p1", "r1", 2),  // lowest
            createScore("p1", "r1", 4),
            createScore("p1", "r1", 6),
            createScore("p1", "r1", 8),
            createScore("p1", "r1", 10)  // highest
        )
        // Middle: 4, 6, 8. Avg = 6.0. finalScore = 16 - 6.0 = 10.0
        
        val result = calculateStatistics(
            participants = listOf(participant1),
            cabangList = listOf(cabang1),
            roundsByCabang = mapOf("c1" to listOf(round1)),
            allScores = scores
        )
        
        val p1Result = result.branchStats[0].results.find { it.participant.id == "p1" }
        assertEquals(10.0, p1Result?.finalScore ?: 0.0, 0.01)
    }

    @Test
    fun `calculateRoundScore - with outliers`() {
        val scores = listOf(
            createScore("p1", "r1", 1),  // lowest
            createScore("p1", "r1", 3),
            createScore("p1", "r1", 3),
            createScore("p1", "r1", 3),
            createScore("p1", "r1", 15) // outlier highest
        )
        // Middle: 3, 3, 3. Avg = 3.0. finalScore = 16 - 3.0 = 13.0
        
        val result = calculateStatistics(
            participants = listOf(participant1),
            cabangList = listOf(cabang1),
            roundsByCabang = mapOf("c1" to listOf(round1)),
            allScores = scores
        )
        
        val p1Result = result.branchStats[0].results.find { it.participant.id == "p1" }
        assertEquals(13.0, p1Result?.finalScore ?: 0.0, 0.01)
    }

    @Test
    fun `ranking - identical scores get same rank and next rank skips`() {
        val scores = listOf(
            // P1 scores: 5x2 -> middle 2 -> avg 2 -> score 14
            createScore("p1", "r1", 2), createScore("p1", "r1", 2), createScore("p1", "r1", 2), 
            createScore("p1", "r1", 2), createScore("p1", "r1", 2),
            
            // P2 scores: 5x2 -> score 14
            createScore("p2", "r1", 2), createScore("p2", "r1", 2), createScore("p2", "r1", 2), 
            createScore("p2", "r1", 2), createScore("p2", "r1", 2),

            // P3 scores: 5x5 -> middle 5 -> avg 5 -> score 11
            createScore("p3", "r1", 5), createScore("p3", "r1", 5), createScore("p3", "r1", 5), 
            createScore("p3", "r1", 5), createScore("p3", "r1", 5)
        )
        
        val result = calculateStatistics(
            participants = listOf(participant1, participant2, participant3),
            cabangList = listOf(cabang1),
            roundsByCabang = mapOf("c1" to listOf(round1)),
            allScores = scores
        )
        
        val p1Rank = result.branchStats[0].results.find { it.participant.id == "p1" }?.rank
        val p2Rank = result.branchStats[0].results.find { it.participant.id == "p2" }?.rank
        val p3Rank = result.branchStats[0].results.find { it.participant.id == "p3" }?.rank
        
        assertEquals(1, p1Rank)
        assertEquals(1, p2Rank)
        assertEquals(3, p3Rank) // Rank 2 skipped
    }

    @Test
    fun `All-Around - missing branches count as 0`() {
        val cabang2 = Cabang(id = "c2", name = "Meja Lompat", order = 2)
        val round2 = Round(id = "r2", name = "Ronde 1", order = 1)

        val scores = listOf(
            // P1 follows only C1: score 14
            createScore("p1", "r1", 2), createScore("p1", "r1", 2), createScore("p1", "r1", 2), 
            createScore("p1", "r1", 2), createScore("p1", "r1", 2),
            
            // P2 follows C1: score 10 AND C2: score 10 -> total 20
            createScore("p2", "r1", 6), createScore("p2", "r1", 6), createScore("p2", "r1", 6), 
            createScore("p2", "r1", 6), createScore("p2", "r1", 6),
            createScore("p2", "r2", 6), createScore("p2", "r2", 6), createScore("p2", "r2", 6), 
            createScore("p2", "r2", 6), createScore("p2", "r2", 6)
        )

        val result = calculateStatistics(
            participants = listOf(participant1, participant2),
            cabangList = listOf(cabang1, cabang2),
            roundsByCabang = mapOf("c1" to listOf(round1), "c2" to listOf(round2)),
            allScores = scores
        )

        val p1AllAround = result.allAroundStats.results.find { it.participant.id == "p1" }
        val p2AllAround = result.allAroundStats.results.find { it.participant.id == "p2" }

        assertEquals(14.0, p1AllAround?.totalScore ?: 0.0, 0.01)
        assertEquals(20.0, p2AllAround?.totalScore ?: 0.0, 0.01)
        assertEquals(1, p2AllAround?.rank)
        assertEquals(2, p1AllAround?.rank)
    }

    private fun createScore(pId: String, rId: String, error: Int) = Score(
        judgeId = "j", judgeName = "n", judgeNumber = 1, sessionId = rId, 
        movements = emptyMap(), totalError = error, finalScore = 320.0 - error, isSubmitted = true,
        submittedAt = 0L, groupId = "g", participantId = pId, competitionId = "c"
    )
}
