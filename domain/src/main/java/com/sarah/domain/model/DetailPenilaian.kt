package com.sarah.domain.model

enum class SessionFilter {
    SEMUA, SESI_1, SESI_2
}

data class PesertaSummaryModel(
    val participantId: String,
    val participantName: String,
    val rankingPosition: Int,
    val finalScore: Double,
    val isComplete: Boolean,
    val judgeScores: List<Double>,
    val trimmedScore: Double
)

data class GerakanDetailModel(
    val movementId: String,
    val movementName: String,
    val imageBase64: String?,
    val sessionNumber: Int,
    val judgeScoresDetail: List<JudgeScoreDetail>
)

data class JudgeScoreDetail(
    val judgeId: String,
    val judgeNumber: Int,
    val score: Int,
    val note: String
)

data class SessionSummaryModel(
    val sessionNumber: Int,
    val totalMovements: Int,
    val totalError: Int,
    val sessionScore: Double
)

data class FinalSummaryModel(
    val participantName: String,
    val rankingPosition: Int,
    val totalMovements: Int,
    val totalErrorOverall: Int,
    val finalScore: Double,
    val isComplete: Boolean,
    val perJuriScores: List<Double>,
    val sessions: List<SessionSummaryModel>
)

data class PesertaDetailModel(
    val participantId: String,
    val participantName: String,
    val rankingPosition: Int,
    val movementsBySession: Map<Int, List<GerakanDetailModel>>,
    val finalSummary: FinalSummaryModel
)

data class DetailPenilaianData(
    val pesertaSummaries: List<PesertaSummaryModel>,
    val allMovements: Map<Int, List<GerakanDetailModel>>, // Grouped by session number
    val competitionName: String,
    val cabangName: String,
    val totalPeserta: Int,
    val totalSessions: Int
)
