package com.sarah.features.admin.judge.list

import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sarah.features.admin.judge.list.section.EmptyJudge
import com.sarah.features.admin.judge.list.section.JudgeCard
import com.sarah.uikit.ui.component.JuriSnackbarHost
import com.sarah.uikit.ui.component.JuriSnackbarHostState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JudgeListScreen(
    state: JudgeListUiState,
    onEvent: (JudgeListEvent) -> Unit,
    snackbarHostState: JuriSnackbarHostState,
) {

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { onEvent(JudgeListEvent.OnAddClick) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(size = 16.dp),
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = "Tambah Juri")
                }
            },
        ) { padding ->
            if (state.judges.isEmpty()) {
                EmptyJudge(modifier = Modifier.padding(paddingValues = padding))
            } else {
                LazyColumn(
                    modifier = Modifier.padding(paddingValues = padding),
                    contentPadding = PaddingValues(all = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(space = 12.dp),
                ) {
                    items(
                        items = state.judges,
                        key = { it.uid },
                    ) { judge ->
                        JudgeCard(
                            judge = judge,
                            onClick = { onEvent(JudgeListEvent.OnJudgeClick(judge.uid)) },
                            onDelete = { onEvent(JudgeListEvent.OnDeleteClick(judge.uid, judge.username)) }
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
