package com.sarah.features.judge.groupselection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sarah.domain.constant.REQUIRED_JUDGE_COUNT
import com.sarah.features.judge.groupselection.section.GroupCard
import com.sarah.features.judge.groupselection.section.ReadyProgressBar
import com.sarah.uikit.ui.component.JuriSnackbarHost
import com.sarah.uikit.ui.component.JuriSnackbarHostState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupSelectionScreen(
    state: GroupSelectionUiState,
    event: (GroupSelectionEvent) -> Unit,
    snackbarHostState: JuriSnackbarHostState,
    ) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            state.session?.let { _ ->
                ReadyProgressBar(
                    readyCount = state.readyCount,
                    total = REQUIRED_JUDGE_COUNT,
                )
            }

            if (state.groups.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Belum ada kelompok terdaftar",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.groups) { group ->
                        val isCompleted = state.isGroupCompleted(group)
                        GroupCard(
                            group = group,
                            isCurrentUserReady = state.isReady(group),
                            isSubmitted = state.isSubmitted(group),
                            isCompleted = isCompleted,
                            readyCount = state.getReadyCountFor(group),
                            isLoading = state.loadingGroup == group,
                            onReadyClick = { 
                                if (isCompleted) {
                                    event(GroupSelectionEvent.ShowError("Kelompok ini sudah selesai dinilai"))
                                } else if (state.isSubmitted(group)) {
                                    event(GroupSelectionEvent.OnGroupClick(group))
                                } else {
                                    event(GroupSelectionEvent.OnReadyClick(group))
                                }
                            },
                        )
                    }
                }
            }
        }

        JuriSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(alignment = Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}