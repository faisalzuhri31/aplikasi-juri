package com.sarah.features.judge.scoring

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sarah.features.judge.scoring.section.CurrentMovementCard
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
    BackHandler(enabled = !state.isSubmitted) {
        event(ScoringEvent.OnBackPressed)
    }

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { event(ScoringEvent.OnPreviousUnscored) },
                            enabled = state.currentMovementIndex > 0,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.ChevronLeft, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sebelumnya")
                        }

                        Button(
                            onClick = {
                                if (state.remainingMovements.isEmpty()) {
                                    event(ScoringEvent.OnNextStepClick)
                                } else {
                                    event(ScoringEvent.OnNextUnscored)
                                }
                            },
                            enabled = !state.isSubmitted && !state.isInputLoading,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.remainingMovements.isEmpty())
                                    Color(0xFF2E7D32) else MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(if (state.remainingMovements.isEmpty()) "Selesai" else "Berikutnya")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.ChevronRight, null, modifier = Modifier.size(18.dp))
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

        if (state.showConfirmBackDialog) {
            AlertDialog(
                onDismissRequest = { },
                title = {
                    Text(
                        text = "Lanjutkan Penilaian",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Apakah Anda ingin melanjutkan penilaian?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { event(ScoringEvent.OnConfirmContinue) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("OK", fontWeight = FontWeight.SemiBold)
                    }
                },
                modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                containerColor = MaterialTheme.colorScheme.surface,
                textContentColor = MaterialTheme.colorScheme.onSurface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
