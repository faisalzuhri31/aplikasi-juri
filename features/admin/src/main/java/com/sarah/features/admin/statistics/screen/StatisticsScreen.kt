package com.sarah.features.admin.statistics.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sarah.domain.model.GroupAllAroundResult
import com.sarah.domain.model.GroupBranchResult
import com.sarah.features.admin.statistics.StatisticsEvent
import com.sarah.features.admin.statistics.StatisticsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    state: StatisticsUiState,
    event: (StatisticsEvent) -> Unit,
) {
    val stats = state.stats

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Statistik Nilai",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { event(StatisticsEvent.OnNavigateBack) }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Branch Selection
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = state.selectedCabangId == null,
                        onClick = { event(StatisticsEvent.OnCabangFilterSelect(null)) },
                        label = { Text("All-Around") },
                    )
                }
                stats?.branchStats?.forEach { branch ->
                    item(key = branch.cabangId) {
                        FilterChip(
                            selected = state.selectedCabangId == branch.cabangId,
                            onClick = { event(StatisticsEvent.OnCabangFilterSelect(branch.cabangId)) },
                            label = { Text(branch.cabangName) },
                        )
                    }
                }
            }

            // Group Filter
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = state.selectedGroup == null,
                        onClick = { event(StatisticsEvent.OnGroupFilterSelect(null)) },
                        label = { Text("Semua Grup") },
                    )
                }
                state.groups.forEach { group ->
                    item(key = group) {
                        FilterChip(
                            selected = state.selectedGroup == group,
                            onClick = { event(StatisticsEvent.OnGroupFilterSelect(group)) },
                            label = { Text(group) },
                        )
                    }
                }
            }

            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Chart item
                    item {
                        GroupBarChart(state = state)
                    }

                    // Ranking List
                    item {
                        Text(
                            text = if (state.selectedCabangId == null) "Peringkat Kelompok (All-Around)" else "Peringkat Kelompok (Cabang)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    if (state.selectedCabangId == null) {
                        val allAroundResults = stats?.allAroundStats?.results
                            ?.filter { state.selectedGroup == null || it.groupName == state.selectedGroup }
                            ?: emptyList()

                        if (allAroundResults.isEmpty()) {
                            item { EmptyState() }
                        } else {
                            itemsIndexed(allAroundResults) { _, result ->
                                AllAroundRankCard(result = result, onClick = { event(StatisticsEvent.OnGroupClick(result.groupName)) })
                            }
                        }
                    } else {
                        val branch = stats?.branchStats?.find { it.cabangId == state.selectedCabangId }
                        val branchResults = branch?.results
                            ?.filter { state.selectedGroup == null || it.groupName == state.selectedGroup }
                            ?: emptyList()

                        if (branchResults.isEmpty()) {
                            item { EmptyState() }
                        } else {
                            itemsIndexed(branchResults) { _, result ->
                                BranchRankCard(result = result, onClick = { event(StatisticsEvent.OnGroupClick(result.groupName)) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupBarChart(state: StatisticsUiState) {
    val groupScores = state.groupScores
    if (groupScores.isEmpty()) return

    val primaryColor = MaterialTheme.colorScheme.primary

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Skor per Kelompok",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            val maxValue = remember(groupScores) {
                groupScores.values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
            ) {
                groupScores.entries.sortedBy { it.key }.forEach { (group, score) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = String.format("%.1f", score),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = primaryColor,
                        )

                        val barHeightFraction = (score / maxValue).toFloat()

                        Canvas(
                            modifier = Modifier
                                .width(32.dp)
                                .height((120 * barHeightFraction).coerceAtLeast(8f).dp)
                                .padding(top = 4.dp),
                        ) {
                            drawRoundRect(
                                color = primaryColor,
                                size = Size(size.width, size.height),
                                cornerRadius = CornerRadius(6.dp.toPx()),
                            )
                        }

                        Text(
                            text = group,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AllAroundRankCard(result: GroupAllAroundResult, onClick: () -> Unit) {
    RankCard(
        rank = result.rank,
        name = result.groupName,
        group = "Kelompok",
        scoreLabel = "Total Skor",
        scoreValue = String.format("%.1f", result.totalScore),
        secondaryInfo = null,
        isSubmitted = result.totalScore > 0,
        onClick = onClick
    )
}

@Composable
private fun BranchRankCard(result: GroupBranchResult, onClick: () -> Unit) {
    val hasScores = result.roundResults.any { it.totalError > 0 || it.score > 0 }
    val totalError = result.roundResults.sumOf { it.totalError }
    
    RankCard(
        rank = result.rank,
        name = result.groupName,
        group = "Kelompok",
        scoreLabel = "Skor Akhir",
        scoreValue = String.format("%.1f", result.finalScore),
        secondaryInfo = if (hasScores) "Total Error: $totalError" else "Menunggu Penilaian",
        isSubmitted = hasScores,
        onClick = onClick
    )
}

@Composable
private fun RankCard(
    rank: Int,
    name: String,
    group: String,
    scoreLabel: String,
    scoreValue: String,
    secondaryInfo: String? = null,
    isSubmitted: Boolean = true,
    onClick: () -> Unit
) {
    val rankColor = when (rank) {
        1 -> Color(0xFFD4A017)
        2 -> Color(0xFF9E9E9E)
        3 -> Color(0xFFCD7F32)
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Rank badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .padding(end = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (rank <= 3) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = rankColor,
                        modifier = Modifier.size(40.dp),
                    )
                }
                Text(
                    text = rank.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (isSubmitted) {
                        Text(
                            text = " ✓",
                            color = Color(0xFF4CAF50),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Text(
                    text = group,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = scoreValue,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = scoreLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                secondaryInfo?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Belum ada data nilai",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
