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
            if (state.sessions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Belum ada sesi penilaian",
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
                        SessionCard(
                            round = session,
                            isSubmitted = state.isSubmitted(session.id),
                            isCompleted = state.isSessionCompleted(session.id),
                            onSessionClick = { 
                                if (state.isSessionCompleted(session.id)) {
                                    event(SessionSelectionEvent.ShowError("Sesi ini sudah selesai dinilai"))
                                } else {
                                    event(SessionSelectionEvent.OnSessionClick(session.id))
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
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}
