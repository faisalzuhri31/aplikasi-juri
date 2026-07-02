package com.sarah.features.judge.groupselection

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
import com.sarah.features.judge.groupselection.section.GroupCard
import com.sarah.features.judge.groupselection.section.ReadyProgressBar
import com.sarah.uikit.ui.component.JuriSnackbarHost

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupSelectionScreen(
    state: GroupSelectionUiState,
    event: (GroupSelectionEvent) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            TopAppBar(
                title = {
                    Text(
                        text = "Pilih Kelompok",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )

            state.session?.let { _ ->
                ReadyProgressBar(
                    readyCount = state.readyCount,
                    total = 5,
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
                        GroupCard(
                            group = group,
                            isCurrentUserReady = state.isReady(group),
                            isLoading = state.loadingGroup == group,
                            onReadyClick = { event(GroupSelectionEvent.OnReadyClick(group)) },
                        )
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