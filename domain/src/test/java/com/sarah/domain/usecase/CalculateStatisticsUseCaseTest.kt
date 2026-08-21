package com.sarah.domain.usecase

import com.sarah.domain.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class CalculateStatisticsUseCaseTest {

    private val calculateStatistics = CalculateStatisticsUseCase()

    private val participant1 = Participant(id = "p1", name = "Peserta 1", group = "Grup A")
    private val participant2 = Participant(id = "p2", name = "Peserta 2", group = "Grup B")
    private val participant3 = Participant(id = "p3", name = "Peserta 3", group = "Grup C")
    
    private val cabang1 = Cabang(id = "c1", name = "Lantai", order = 1)
    private val round1 = Round(id = "r1", name = "Ronde 1", order = 1)

    @Test
    fun `calculateRoundScore - group score is 320 minus total error`() {
        val scores = listOf(
            createScore("p1", "r1", 10),
            createScore("p2", "r1", 20)
        )
        
        val result = calculateStatistics(
            participants = listOf(participant1, participant2),
            cabangList = listOf(cabang1),
            roundsByCabang = mapOf("c1" to listOf(round1)),
            allScores = scores
        )
        
        val gAResult = result.branchStats[0].results.find { it.groupName == "Grup A" }
        val gBResult = result.branchStats[0].results.find { it.groupName == "Grup B" }
        
        // Grup A: p1 (error 10) -> score 310
        assertEquals(310.0, gAResult?.finalScore ?: 0.0, 0.01)
        // Grup B: p2 (error 20) -> score 300
        assertEquals(300.0, gBResult?.finalScore ?: 0.0, 0.01)
    }

    @Test
    fun `calculateRoundScore - incomplete group gets 0`() {
        // Grup A has p1 and a new p1_2
        val p1_2 = Participant(id = "p1_2", name = "Peserta 1.2", group = "Grup A")
        
        val scores = listOf(
            createScore("p1", "r1", 10)
            // p1_2 has no score
        )
        
        val result = calculateStatistics(
            participants = listOf(participant1, p1_2),
            cabangList = listOf(cabang1),
            roundsByCabang = mapOf("c1" to listOf(round1)),
            allScores = scores
        )
        
        val gAResult = result.branchStats[0].results.find { it.groupName == "Grup A" }
        assertEquals(0.0, gAResult?.finalScore ?: 0.0, 0.01)
    }

    @Test
    fun `mitigation - handles whitespace in group names and IDs`() {
        // Participant with trailing space in group
        val pDirty = Participant(id = "p1 ", name = "Peserta 1", group = "Grup A ")
        
        val scores = listOf(
            // Score with trailing space in IDs
            createScore("p1 ", "r1 ", 10)
        )
        
        val result = calculateStatistics(
            participants = listOf(pDirty),
            cabangList = listOf(cabang1),
            roundsByCabang = mapOf("c1" to listOf(round1)),
            allScores = scores
        )
        
        val gAResult = result.branchStats[0].results.find { it.groupName == "Grup A" }
        assertNotNull("Group A should be found despite spaces", gAResult)
        assertEquals(310.0, gAResult?.finalScore ?: 0.0, 0.01)
    }

    @Test
    fun `ranking - identical scores get same rank and next rank skips`() {
        val scores = listOf(
            createScore("p1", "r1", 10), // Score 310
            createScore("p2", "r1", 10), // Score 310
            createScore("p3", "r1", 20)  // Score 300
        )
        
        val result = calculateStatistics(
            participants = listOf(participant1, participant2, participant3),
            cabangList = listOf(cabang1),
            roundsByCabang = mapOf("c1" to listOf(round1)),
            allScores = scores
        )
        
        val gARank = result.branchStats[0].results.find { it.groupName == "Grup A" }?.rank
        val gBRank = result.branchStats[0].results.find { it.groupName == "Grup B" }?.rank
        val gCRank = result.branchStats[0].results.find { it.groupName == "Grup C" }?.rank
        
        assertEquals(1, gARank)
        assertEquals(1, gBRank)
        assertEquals(3, gCRank)
    }

    private fun createScore(pId: String, rId: String, error: Int) = Score(
        judgeId = "j", judgeName = "n", judgeNumber = 1, sessionId = rId, 
        movements = emptyMap(), totalError = error, finalScore = 320.0 - error, isSubmitted = true,
        submittedAt = 0L, groupId = "g", participantId = pId, competitionId = "c"
    )
}
