package com.sarah.features.judge.scoring

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sarah.domain.constant.REQUIRED_JUDGE_COUNT
import com.sarah.features.judge.scoring.section.CurrentMovementCard
import com.sarah.features.judge.scoring.section.ReadyProgressBar
import com.sarah.features.judge.scoring.section.TotalErrorCard
import com.sarah.uikit.ui.component.JuriSnackbarHost
import com.sarah.uikit.ui.component.JuriSnackbarHostState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoringScreen(
    state: ScoringUiState,
    event: (ScoringEvent) -> Unit,
    snackbarHostState: JuriSnackbarHostState,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = state.participant?.name ?: "Penilaian",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = state.participant?.group ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )

            if (!state.isLastMovement) {
                ReadyProgressBar(
                    readyCount = state.readyCount,
                    total = REQUIRED_JUDGE_COUNT,
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                state.currentMovement?.let { movement ->
                    item(key = "current_${movement.id}") {
                        CurrentMovementCard(
                            movement = movement,
                            selectedScore = state.scoreInputs[movement.id],
                            onScoreSelect = { event(ScoringEvent.OnScoreSelect(movement.id, it)) },
                            onInputScore = { event(ScoringEvent.OnInputScore(movement.id, it)) },
                            isEnabled = !state.isSubmitted,
                            isInputLoading = state.isInputLoading,
                        )
                    }
                }

                item(key = "total") {
                    TotalErrorCard(
                        totalError = state.totalError,
                        scoreCount = state.scoreInputs.size,
                        total = state.movements.size,
                    )
                }

                item(key = "actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (!state.isSubmitted) {
                            val isLastMovement = state.isLastMovement
                            val isCurrentUserReady = state.isCurrentUserReady
                            val isCurrentMovementScored = state.isCurrentMovementScored

                            Button(
                                onClick = {
                                    if (isLastMovement) {
                                        event(ScoringEvent.OnNextStepClick)
                                    } else {
                                        event(ScoringEvent.OnReadyToNextClick)
                                    }
                                },
                                enabled = (isLastMovement && state.isCurrentMovementSaved) ||
                                        (!isLastMovement && !isCurrentUserReady && isCurrentMovementScored),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!isLastMovement && isCurrentUserReady)
                                        Color(0xFF2E7D32)
                                    else MaterialTheme.colorScheme.secondary,
                                    disabledContainerColor =
                                    MaterialTheme.colorScheme.onSurface.copy(0.12f),
                                ),
                            ) {
                                if (!isLastMovement) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .padding(end = 4.dp),
                                    )
                                }
                                Text(
                                    text = when {
                                        isLastMovement -> "Selesai & Lanjut"
                                        isCurrentUserReady -> "Menunggu juri lain... (${state.readyCount}/$REQUIRED_JUDGE_COUNT)"
                                        else -> "Ready to Next"
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        if (state.isSubmitted) {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFE8F5E9),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "✓ Nilai sudah disubmit\nMenunggu sesi berikutnya...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF2E7D32),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                )
                            }
                        }
                    }
                }

                item(key = "bottom_space") { Spacer(Modifier.height(24.dp)) }
            }
        }

        JuriSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}