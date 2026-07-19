package com.sarah.features.judge.sessionselection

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
import com.sarah.features.judge.groupselection.section.ReadyProgressBar
import com.sarah.features.judge.sessionselection.section.SessionCard
import com.sarah.uikit.ui.component.JuriSnackbarHost
import com.sarah.uikit.ui.component.JuriSnackbarHostState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionSelectionScreen(
    state: SessionSelectionUiState,
    event: (SessionSelectionEvent) -> Unit,
    snackbarHostState: JuriSnackbarHostState,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            ReadyProgressBar(
                readyCount = state.readyCount,
                total = REQUIRED_JUDGE_COUNT,
            )

            if (state.sessions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Belum ada sesi terdaftar",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.sessions) { session ->
                        val isCompleted = state.isSessionCompleted(session.id)
                        SessionCard(
                            round = session,
                            isCurrentUserReady = state.isReady(session.id),
                            isSubmitted = state.isSubmitted(session.id),
                            isCompleted = isCompleted,
                            readyCount = state.getReadyCountFor(session.id),
                            isLoading = state.loadingSessionId == session.id,
                            onReadyClick = {
                                if (isCompleted) {
                                    event(SessionSelectionEvent.ShowError("Sesi ini sudah selesai dinilai untuk kelompok & cabang ini"))
                                } else if (state.isSubmitted(session.id)) {
                                    event(SessionSelectionEvent.OnSessionClick(session.id))
                                } else {
                                    event(SessionSelectionEvent.OnReadyClick(session.id))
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
