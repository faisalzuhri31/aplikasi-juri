package com.sarah.features.admin.statistics.screen

import android.util.Base64
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarah.domain.model.*
import com.sarah.features.admin.statistics.DetailPenilaianEvent
import com.sarah.features.admin.statistics.DetailPenilaianUiState
import com.sarah.features.admin.statistics.SortBy

val JudgeColors = mapOf(
    1 to Color(0xFF2196F3),  // Blue
    2 to Color(0xFF4CAF50),  // Green
    3 to Color(0xFFFF9800)   // Orange
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPenilaianScreen(
    state: DetailPenilaianUiState,
    event: (DetailPenilaianEvent) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSheet by remember { mutableStateOf(false) }

    LaunchedEffect(state.selectedPesertaId) {
        showSheet = state.selectedPesertaId != null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Detail Penilaian ${state.data?.cabangName ?: ""}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.data?.competitionName ?: "Statistik Kelompok",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { event(DetailPenilaianEvent.OnBackPressed) }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            state.data?.let { data ->
                SummarySection(data)
                
                if (data.totalSessions > 1) {
                    FilterAndSortSection(
                        sessionFilter = state.sessionFilter,
                        sortBy = state.sortBy,
                        onSessionChange = { event(DetailPenilaianEvent.OnSessionFilterChange(it)) },
                        onSortChange = { event(DetailPenilaianEvent.OnSortChange(it)) }
                    )
                } else {
                    // Still show sort toggle? 
                    // The prompt said "Auto-hide toggle if competition has only 1 session"
                    // referring to the Session Toggle.
                    SortOnlySection(
                        sortBy = state.sortBy,
                        onSortChange = { event(DetailPenilaianEvent.OnSortChange(it)) }
                    )
                }

                val sortedList = remember(data.pesertaSummaries, state.sortBy) {
                    when (state.sortBy) {
                        SortBy.RANKING -> data.pesertaSummaries.sortedBy { it.rankingPosition }
                        SortBy.NAMA -> data.pesertaSummaries.sortedBy { it.participantName }
                    }
                }

                if (sortedList.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Belum ada data penilaian", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(sortedList) { peserta ->
                            PesertaRankingCard(
                                peserta = peserta,
                                onClick = { event(DetailPenilaianEvent.OnPesertaTap(peserta.participantId)) }
                            )
                        }
                    }
                }
            }

            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            if (state.error != null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = state.error, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showSheet && state.selectedPesertaId != null) {
        val selectedPeserta = state.data?.pesertaSummaries?.find { it.participantId == state.selectedPesertaId }
        ModalBottomSheet(
            onDismissRequest = { event(DetailPenilaianEvent.OnExpandedPesertaClose) },
            sheetState = sheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() },
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(0.9f)
        ) {
            selectedPeserta?.let {
                PesertaDetailContent(
                    peserta = it,
                    allMovements = state.data.allMovements,
                    expandedNotesMovementIds = state.expandedNotesMovementIds,
                    onNotesToggle = { id -> event(DetailPenilaianEvent.OnNotesToggle(id)) }
                )
            }
        }
    }
}

@Composable
fun SummarySection(data: DetailPenilaianData) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "📊 Ringkasan Kelompok",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Total Peserta: ${data.totalPeserta}")
            Text(text = "Cabang: ${data.cabangName}")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Status: ")
                Text(
                    text = "Selesai",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50)
                )
            }
        }
    }
}

@Composable
fun SortOnlySection(
    sortBy: SortBy,
    onSortChange: (SortBy) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(text = "Sort By:", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SortBy.entries.forEach { sort ->
                FilterChip(
                    selected = sortBy == sort,
                    onClick = { onSortChange(sort) },
                    label = { Text(if (sort == SortBy.RANKING) "Ranking" else "Nama A-Z") }
                )
            }
        }
    }
}

@Composable
fun FilterAndSortSection(
    sessionFilter: SessionFilter,
    sortBy: SortBy,
    onSessionChange: (SessionFilter) -> Unit,
    onSortChange: (SortBy) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(text = "Toggle Session Filter:", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SessionFilter.entries.forEach { filter ->
                FilterChip(
                    selected = sessionFilter == filter,
                    onClick = { onSessionChange(filter) },
                    label = { Text(filter.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(text = "Sort By:", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SortBy.entries.forEach { sort ->
                FilterChip(
                    selected = sortBy == sort,
                    onClick = { onSortChange(sort) },
                    label = { Text(if (sort == SortBy.RANKING) "Ranking" else "Nama A-Z") }
                )
            }
        }
    }
}

@Composable
fun PesertaRankingCard(
    peserta: PesertaSummaryModel,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RankBadge(rank = peserta.rankingPosition)
            
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = peserta.participantName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (peserta.isComplete) {
                        Text(text = " ✓", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                    }
                }
                
                Text(
                    text = peserta.judgeScores.joinToString(" | ") { String.format("%.1f", it) } + " | Trimmed: ${String.format("%.1f", peserta.trimmedScore)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Text(
                text = String.format("%.2f", peserta.finalScore),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun RankBadge(rank: Int) {
    val color = when (rank) {
        1 -> Color(0xFFD4A017)
        2 -> Color(0xFF9E9E9E)
        3 -> Color(0xFFCD7F32)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    
    Box(
        modifier = Modifier
            .size(32.dp)
            .padding(end = 8.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = rank.toString(),
            color = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

@Composable
fun PesertaDetailContent(
    peserta: PesertaSummaryModel,
    allMovements: Map<Int, List<GerakanDetailModel>>,
    expandedNotesMovementIds: Set<String>,
    onNotesToggle: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = peserta.participantName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Ranking: #${peserta.rankingPosition} | Score: ${String.format("%.2f", peserta.finalScore)} ${if (peserta.isComplete) "✓" else ""}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        
        allMovements.forEach { (sessionOrder, movements) ->
            item {
                Text(
                    text = "🔷 SESI ${if (sessionOrder == 1) "PERTAMA" else if (sessionOrder == 2) "KEDUA" else sessionOrder.toString()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            items(movements) { movement ->
                MovementDetailCard(
                    movement = movement,
                    isNotesExpanded = expandedNotesMovementIds.contains(movement.movementId),
                    onNotesToggle = { onNotesToggle(movement.movementId) }
                )
            }
        }
        
        item {
            FinalSummarySection(peserta, allMovements)
        }
    }
}

@Composable
fun MovementDetailCard(
    movement: GerakanDetailModel,
    isNotesExpanded: Boolean,
    onNotesToggle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            movement.imageBase64?.let { base64 ->
                Base64Image(
                    base64 = base64,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            Text(
                text = "Gerakan ${movement.sessionNumber}: ${movement.movementName}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(text = "Nilai Penilaian:", style = MaterialTheme.typography.labelMedium)
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                movement.judgeScoresDetail.forEach { detail ->
                    JudgeScoreChip(detail)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNotesToggle() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notes,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isNotesExpanded) "Collapse Notes" else "${movement.judgeScoresDetail.count { it.note.isNotBlank() }} Notes (Tap to expand)",
                    style = MaterialTheme.typography.labelSmall,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                )
            }
            
            AnimatedVisibility(visible = isNotesExpanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    movement.judgeScoresDetail.filter { it.note.isNotBlank() }.forEach { detail ->
                        Text(
                            text = "📝 Note dari Juri ${detail.judgeNumber}: \"${detail.note}\"",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun JudgeScoreChip(detail: JudgeScoreDetail) {
    Surface(
        color = JudgeColors[detail.judgeNumber]?.copy(alpha = 0.1f) ?: Color.Gray.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, JudgeColors[detail.judgeNumber] ?: Color.Gray),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = "Juri ${detail.judgeNumber}",
                style = MaterialTheme.typography.labelSmall,
                color = JudgeColors[detail.judgeNumber] ?: Color.Gray,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Score: ${detail.score}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun FinalSummarySection(
    peserta: PesertaSummaryModel,
    allMovements: Map<Int, List<GerakanDetailModel>>
) {
    val totalMovements = allMovements.values.sumOf { it.size }
    val totalErrorOverall = (16.0 - peserta.finalScore).toInt().coerceAtLeast(0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "🏆 RINGKASAN AKHIR",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            Text(text = "Total Gerakan: $totalMovements")
            Text(text = "Total Error Keseluruhan: $totalErrorOverall")
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Final Score: ${String.format("%.2f", peserta.finalScore)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (peserta.finalScore < 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Nilai Per-Juri:", style = MaterialTheme.typography.labelMedium)
            peserta.judgeScores.forEachIndexed { index, score ->
                Text(text = "• Juri ${index + 1}: ${String.format("%.1f", score)}", style = MaterialTheme.typography.bodySmall)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Ranking: #${peserta.rankingPosition} di Kelompok", fontWeight = FontWeight.Bold)
            Text(text = "Status: ${if (peserta.isComplete) "Selesai ✓" else "Belum Lengkap"}")
        }
    }
}

@Composable
fun Base64Image(base64: String, modifier: Modifier = Modifier) {
    val bitmap = remember(base64) {
        try {
            val decodedString = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
        } catch (e: Exception) {
            null
        }
    }
    
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Image, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = Arrangement.Top,
        content = { content() }
    )
}
