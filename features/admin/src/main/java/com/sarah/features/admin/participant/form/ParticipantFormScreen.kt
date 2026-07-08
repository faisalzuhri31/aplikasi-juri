package com.sarah.features.admin.participant.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sarah.uikit.ui.component.JuriPrimaryButton
import com.sarah.uikit.ui.component.JuriSnackbarHost
import com.sarah.uikit.ui.component.JuriSnackbarHostState
import com.sarah.uikit.ui.component.JuriTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticipantFormScreen(
    state: ParticipantFormUiState,
    event: (ParticipantFormEvent) -> Unit,
    snackbarHostState: JuriSnackbarHostState,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()) {
            TopAppBar(
                title = {
                    Text(
                        text = "Tambah Peserta",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { event(ParticipantFormEvent.OnNavigateBack) }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                JuriTextField(
                    value = state.name,
                    onValueChange = { event(ParticipantFormEvent.OnNameChange(name = it)) },
                    label = "Nama Peserta",
                    placeholder = "Budi Santoso",
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Person, null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    errorMessage = state.nameError,
                    imeAction = ImeAction.Next,
                    enabled = !state.isLoading,
                )

                JuriTextField(
                    value = state.group,
                    onValueChange = { event(ParticipantFormEvent.OnGroupChange(group = it)) },
                    label = "Kelompok",
                    placeholder = "Kelompok A",
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Group, null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    errorMessage = state.groupError,
                    imeAction = ImeAction.Next,
                    enabled = !state.isLoading,
                )

                JuriTextField(
                    value = state.order,
                    onValueChange = { event(ParticipantFormEvent.OnOrderChange(order = it)) },
                    label = "Urutan Tampil",
                    placeholder = "1",
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Numbers, null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    enabled = !state.isLoading,
                )

                Spacer(Modifier.height(8.dp))

                JuriPrimaryButton(
                    text = "Simpan Peserta",
                    onClick = { event(ParticipantFormEvent.OnSaveClick) },
                    isLoading = state.isLoading,
                    enabled = state.name.isNotBlank() && state.group.isNotBlank(),
                )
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