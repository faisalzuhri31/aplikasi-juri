package com.sarah.features.judge.participantselection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sarah.features.judge.participantselection.section.ParticipantSelectionCard
import com.sarah.uikit.ui.component.JuriSnackbarHost
import com.sarah.uikit.ui.component.JuriSnackbarHostState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticipantSelectionScreen(
    state: ParticipantSelectionUiState,
    event: (ParticipantSelectionEvent) -> Unit,
    hostState: JuriSnackbarHostState,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Pilih Peserta",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        state.session?.activeGroup?.let { group ->
                            Text(
                                text = group,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )

            if (state.participants.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Belum ada peserta terdaftar",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(
                        items = state.participants,
                        key = { it.id },
                    ) { participant ->
                        val isCurrentUserSelected = state.getCurrentUserSelectedParticipant(state.currentUserUid) == participant.id
                        val isDisabled = state.isParticipantTakenByOther(participant.id, state.currentUserUid)
                        val isSubmitted = state.isParticipantSubmitted(participant.id)

                        ParticipantSelectionCard(
                            participant = participant,
                            isMine = isCurrentUserSelected,
                            isDisabled = isDisabled,
                            assignedJudge = state.getJuriNamesForParticipant(participant.id).firstOrNull(),
                            isSubmitted = isSubmitted,
                            onClick = {
                                if (!isDisabled) {
                                    event(ParticipantSelectionEvent.OnNavigateToScoring(participant.id))
                                } else {
                                    event(ParticipantSelectionEvent.ShowError("Peserta sudah dipilih juri lain"))
                                }
                            },
                        )
                    }
                }
            }
        }

        JuriSnackbarHost(
            hostState = hostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}
