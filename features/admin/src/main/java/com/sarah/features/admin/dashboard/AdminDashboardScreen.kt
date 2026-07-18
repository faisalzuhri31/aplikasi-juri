package com.sarah.features.admin.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sarah.features.admin.dashboard.section.AdminMenuCard
import com.sarah.features.admin.dashboard.section.StatCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    state: AdminDashboardUiState,
    event: (AdminDashboardEvent) -> Unit,
) {

    Column(
        modifier = Modifier
            .fillMaxSize(),
    ) {
        state.competition?.let { competition ->
            Surface(
                color = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            ) {
                Text(
                    text = competition.name,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatCard(
                        label = "Peserta",
                        value = state.participantCount.toString(),
                        icon = Icons.Rounded.Group,
                        color = Color(0xFF1565C0),
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        label = "Juri",
                        value = state.judgeCount.toString(),
                        icon = Icons.Rounded.Person,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatCard(
                        label = "Hadir",
                        value = "${state.presentCount}/${state.participantCount}",
                        icon = Icons.Rounded.HowToReg,
                        color = Color(0xFFE65100),
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        label = "Selesai Dinilai",
                        value = "${state.scoredCount}/${state.participantCount}",
                        icon = Icons.Rounded.EmojiEvents,
                        color = Color(0xFF6A1B9A),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Menu items
            item {
                Text(
                    text = "Menu",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            item {
                AdminMenuCard(
                    title = "Manajemen Juri",
                    description = "Buat dan kelola akun juri",
                    icon = Icons.Rounded.Person,
                    iconBgColor = Color(0xFFE3F2FD),
                    iconColor = Color(0xFF1565C0),
                    onClick = { event(AdminDashboardEvent.OnJudgeListClick) },
                )
            }

            item {
                AdminMenuCard(
                    title = "Peserta Lomba",
                    description = "Daftarkan dan lihat peserta",
                    icon = Icons.Rounded.Group,
                    iconBgColor = Color(0xFFE8F5E9),
                    iconColor = Color(0xFF2E7D32),
                    onClick = { event(AdminDashboardEvent.OnParticipantListClick) }
                )
            }

            item {
                AdminMenuCard(
                    title = "Daftar Gerakan",
                    description = "Atur gerakan yang akan dinilai",
                    icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                    iconBgColor = Color(0xFFFFF3E0),
                    iconColor = Color(0xFFE65100),
                    onClick = { event(AdminDashboardEvent.OnMovementListClick) }
                )
            }

            item {
                AdminMenuCard(
                    title = "Manajemen Sesi",
                    description = "Kelola sesi penilaian (Pemanasan, dll)",
                    icon = Icons.Rounded.EmojiEvents,
                    iconBgColor = Color(0xFFF3E5F5),
                    iconColor = Color(0xFF6A1B9A),
                    onClick = { event(AdminDashboardEvent.OnSessionListClick) }
                )
            }

            item {
                AdminMenuCard(
                    title = "Statistik Nilai",
                    description = "Lihat nilai peserta secara realtime",
                    icon = Icons.Rounded.BarChart,
                    iconBgColor = Color(0xFFE1F5FE),
                    iconColor = Color(0xFF0288D1),
                    onClick = { event(AdminDashboardEvent.OnStatisticsClick) }
                )
            }
        }
    }
}