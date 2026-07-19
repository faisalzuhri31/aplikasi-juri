package com.sarah.features.judge.cabang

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
import com.sarah.features.judge.cabang.section.CabangCard
import com.sarah.features.judge.groupselection.section.ReadyProgressBar
import com.sarah.uikit.ui.component.JuriSnackbarHost
import com.sarah.uikit.ui.component.JuriSnackbarHostState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CabangSelectionScreen(
    state: CabangSelectionUiState,
    event: (CabangSelectionEvent) -> Unit,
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

            if (state.cabangList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Belum ada cabang terdaftar",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.cabangList) { cabang ->
                        val isCompleted = state.isCabangCompleted(cabang.id)
                        CabangCard(
                            cabang = cabang,
                            isCurrentUserReady = state.isReady(cabang.id),
                            isSubmitted = state.isSubmitted(cabang.id),
                            isCompleted = isCompleted,
                            readyCount = state.getReadyCountFor(cabang.id),
                            isLoading = state.loadingCabangId == cabang.id,
                            onReadyClick = { 
                                if (isCompleted) {
                                    event(CabangSelectionEvent.ShowError("Cabang ini sudah selesai dinilai untuk kelompok ini"))
                                } else if (state.isSubmitted(cabang.id)) {
                                    event(CabangSelectionEvent.OnCabangClick(cabang.id))
                                } else {
                                    event(CabangSelectionEvent.OnReadyClick(cabang.id))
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