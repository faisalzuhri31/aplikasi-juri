package com.sarah.features.admin.judge.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.sarah.features.admin.judge.enum.JudgeFormMode
import com.sarah.features.admin.judge.form.section.SectionCard
import com.sarah.uikit.ui.component.JuriPrimaryButton
import com.sarah.uikit.ui.component.JuriSnackbarHost
import com.sarah.uikit.ui.component.JuriSnackbarHostState
import com.sarah.uikit.ui.component.JuriTextField

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JudgeFormScreen(
    state: JudgeFormUiState,
    event: (JudgeFormEvent) -> Unit,
    snackbarHostState: JuriSnackbarHostState,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.mode == JudgeFormMode.CREATE)
                            "Tambah Juri" else "Edit Juri",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { event(JudgeFormEvent.OnNavigateBack) }) {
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
                SectionCard(title = "Data Diri") {
                    JuriTextField(
                        value = state.displayName,
                        onValueChange = { event(JudgeFormEvent.OnDisplayNameChange(displayName = it)) },
                        label = "Nama Lengkap",
                        placeholder = "Dr. Sari Dewi, M.Pd",
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Person, null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        errorMessage = state.displayNameError,
                        imeAction = ImeAction.Next,
                        enabled = !state.isLoading,
                    )

                    Spacer(Modifier.height(12.dp))

                    JuriTextField(
                        value = state.expertise,
                        onValueChange = { event(JudgeFormEvent.OnExpertiseChange(expertise = it)) },
                        label = "Keahlian / Gelar",
                        placeholder = "Senam Ritmik, Senam Artistik",
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.School, null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        imeAction = ImeAction.Next,
                        enabled = !state.isLoading,
                    )
                }

                SectionCard(title = "Nomor Juri") {
                    JuriTextField(
                        value = if (state.judgeNumber > 0) state.judgeNumber.toString() else "",
                        onValueChange = { newValue ->
                            val number = newValue.filter { it.isDigit() }.toIntOrNull() ?: 0
                            event(JudgeFormEvent.OnJudgeNumberChange(judgeNumber = number))
                        },
                        label = "Nomor Juri",
                        placeholder = "Masukkan angka (contoh: 1)",
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                        enabled = !state.isLoading,
                    )
                }

                SectionCard(title = "Akun Login") {
                    JuriTextField(
                        value = state.username,
                        onValueChange = { event(JudgeFormEvent.OnUsernameChange(username = it)) },
                        label = "Username",
                        placeholder = "juri1",
                        errorMessage = state.usernameError,
                        imeAction = ImeAction.Next,
                        enabled = !state.isLoading && state.mode == JudgeFormMode.CREATE,
                    )

                    Spacer(Modifier.height(12.dp))

                    JuriTextField(
                        value = state.email,
                        onValueChange = { event(JudgeFormEvent.OnEmailChange(email = it)) },
                        label = "Email",
                        placeholder = "juri@gmail.com",
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Email, null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        errorMessage = state.emailError,
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Email,
                        enabled = !state.isLoading,
                    )

                    if (state.mode == JudgeFormMode.CREATE) {
                        Spacer(Modifier.height(12.dp))

                        JuriTextField(
                            value = state.password,
                            onValueChange = { event(JudgeFormEvent.OnPasswordChange(password = it)) },
                            label = "Password",
                            placeholder = "Min. 6 karakter",
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Lock, null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { event(JudgeFormEvent.OnTogglePasswordVisibility) }) {
                                    Icon(
                                        imageVector = if (state.isPasswordVisible)
                                            Icons.Rounded.Visibility
                                        else Icons.Rounded.VisibilityOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            },
                            visualTransformation = if (state.isPasswordVisible)
                                VisualTransformation.None else PasswordVisualTransformation(),
                            errorMessage = state.passwordError,
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            enabled = !state.isLoading,
                        )
                    }
                }

                if (state.mode == JudgeFormMode.EDIT) {
                    SectionCard(title = "Status Akun") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Akun Aktif",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = if (state.isActive)
                                        "Juri dapat login dan menilai"
                                    else
                                        "Juri tidak dapat login",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = state.isActive,
                                onCheckedChange = { event(JudgeFormEvent.OnIsActiveChange(isActive = it)) },
                                enabled = !state.isLoading,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                JuriPrimaryButton(
                    text = if (state.mode == JudgeFormMode.CREATE)
                        "Buat Akun Juri" else "Simpan Perubahan",
                    onClick = { event(JudgeFormEvent.OnSaveClick) },
                    isLoading = state.isLoading,
                    enabled = state.displayName.isNotBlank()
                            && state.email.isNotBlank()
                            && (state.mode == JudgeFormMode.EDIT
                            || (state.username.isNotBlank() && state.password.isNotBlank())),
                )

                Spacer(Modifier.height(24.dp))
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