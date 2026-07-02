package com.sarah.features.coordinator.screen.attendance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sarah.features.coordinator.screen.attendance.section.AttendanceCard
import com.sarah.features.coordinator.screen.attendance.section.AttendanceEvent
import com.sarah.features.coordinator.screen.attendance.section.AttendanceSummaryBar
import com.sarah.features.coordinator.screen.attendance.section.EmptyAttendance
import com.sarah.uikit.ui.component.JuriSnackbarHost

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    state: AttendanceUiState,
    event: (AttendanceEvent) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Absensi Peserta",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        modifier = Modifier.statusBarsPadding(),
                    )

                    AttendanceSummaryBar(
                        present = state.presentCount,
                        total = state.totalCount,
                    )
                }
            },
        ) { padding ->
            Column(modifier = Modifier.padding(padding)) {

                if (state.groups.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterChip(
                                selected = state.selectedGroup == null,
                                onClick = { event(AttendanceEvent.OnGroupFilterSelect(null)) },
                                label = { Text("Semua") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                        items(state.groups) { group ->
                            FilterChip(
                                selected = state.selectedGroup == group,
                                onClick = { event(AttendanceEvent.OnGroupFilterSelect(group)) },
                                label = { Text(group) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }

                if (state.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else if (state.filteredParticipants.isEmpty()) {
                    EmptyAttendance()
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            items = state.filteredParticipants,
                            key = { it.id },
                        ) { participant ->
                            AttendanceCard(
                                participant = participant,
                                onToggle = {
                                    event(
                                        AttendanceEvent.OnToggleAttendance(
                                            participantId = participant.id,
                                            isPresent = !participant.isPresent,
                                        )
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }

        JuriSnackbarHost(
            data = state.snackbar,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}