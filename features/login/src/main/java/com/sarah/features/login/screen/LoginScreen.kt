package com.sarah.features.login.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarah.features.login.LoginEvent
import com.sarah.features.login.LoginUiState
import com.sarah.features.login.R
import com.sarah.uikit.ui.component.JuriPrimaryButton
import com.sarah.uikit.ui.component.JuriSnackbarHost
import com.sarah.uikit.ui.component.JuriTextField
import com.sarah.uikit.ui.theme.JuriAppTheme

@Composable
internal fun LoginScreen(
    state: LoginUiState,
    event: (LoginEvent) -> Unit,
    onUsernameIme: () -> Unit = {},
    onPasswordIme: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme

    val colorBg = colors.background
    val colorSurface = colors.surface
    val colorPrimary = colors.primary
    val colorOnBg = colors.onBackground

    val isDark = isSystemInDarkTheme()
    val bgImageAlpha = if (isDark) 0.50f else 0.30f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorBg)
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_login),
            contentDescription = "Background Silhouette",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxWidth()
                .fillMaxHeight()
                .alpha(bgImageAlpha)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colorPrimary.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Rhythm\nScore.",
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                color = colorOnBg,
                lineHeight = 52.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Text(
                text = "Sistem Penilaian Senam",
                fontSize = 16.sp,
                color = colorPrimary,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 48.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorSurface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = if (isDark) 0.dp else 2.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    JuriTextField(
                        value = state.username,
                        onValueChange = { event(LoginEvent.OnUsername(it)) },
                        label = "Username",
                        placeholder = "Masukkan username",
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Person, null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        errorMessage = state.usernameError,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                        onImeAction = onUsernameIme,
                        enabled = !state.isLoading,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    JuriTextField(
                        value = state.password,
                        onValueChange = { event(LoginEvent.OnPassword(it)) },
                        label = "Password",
                        placeholder = "Masukkan password",
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Lock, null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            val icon = if (state.isPasswordVisible)
                                Icons.Rounded.Visibility
                            else
                                Icons.Rounded.VisibilityOff

                            IconButton(onClick = { event(
                                LoginEvent.OnPasswordVisible(
                                    isPasswordVisible = !state.isPasswordVisible
                                )
                            ) }) {
                                Icon(
                                    icon,
                                    contentDescription = "Toggle Password",
                                    tint = colorOnBg.copy(alpha = 0.5f)
                                )
                            }
                        },
                        visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        errorMessage = state.passwordError,
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                        onImeAction = onPasswordIme,
                        enabled = !state.isLoading,
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            JuriPrimaryButton(
                text = "Masuk",
                onClick = { event(LoginEvent.OnLogin) },
                isLoading = state.isLoading,
            )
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

@Preview
@Composable
private fun LoginScreenPreview() {
    JuriAppTheme {
        LoginScreen(
            state = LoginUiState(),
            event = {},
        )
    }
}