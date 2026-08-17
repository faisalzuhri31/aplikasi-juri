package com.sarah.uikit.ui.component

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sarah.uikit.ui.theme.ErrorRed
import com.sarah.uikit.ui.theme.ErrorRedIcon
import com.sarah.uikit.ui.theme.ErrorRedLight
import com.sarah.uikit.ui.theme.SuccessGreen
import com.sarah.uikit.ui.theme.SuccessGreenIcon
import com.sarah.uikit.ui.theme.SuccessGreenLight
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlin.coroutines.coroutineContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

enum class SnackbarType { SUCCESS, ERROR }

data class SnackbarData(
    val message: String,
    val type: SnackbarType,
)

@Stable
class JuriSnackbarHostState {
    var currentSnackbar by mutableStateOf<SnackbarData?>(null)
        private set

    suspend fun showSnackbar(data: SnackbarData, duration: Duration = 3000.milliseconds) {
        Log.e("TAG", "showSnackbar: $data | $currentSnackbar")
        currentSnackbar = data
        try {
            delay(duration = duration)
        } finally {
            currentSnackbar = null
            Log.e("TAG", "showSnackbar: $currentSnackbar")
        }
    }
}

@Composable
fun rememberJuriSnackbarHostState(): JuriSnackbarHostState {

    return remember {
        JuriSnackbarHostState()
    }
}

@Composable
fun JuriSnackbarHost(
    hostState: JuriSnackbarHostState,
    modifier: Modifier = Modifier,
) {
    Log.e("TAG", "JuriSnackbarHost: ${hostState.currentSnackbar}" )
    AnimatedVisibility(
        visible = hostState.currentSnackbar != null,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier,
    ) {
        hostState.currentSnackbar?.let {
            JuriSnackbarContent(it)
        }
    }
}

@Composable
private fun JuriSnackbarContent(data: SnackbarData) {
    val backgroundColor = when (data.type) {
        SnackbarType.SUCCESS -> SuccessGreenLight
        SnackbarType.ERROR -> ErrorRedLight
    }
    val contentColor = when (data.type) {
        SnackbarType.SUCCESS -> SuccessGreen
        SnackbarType.ERROR -> ErrorRed
    }
    val iconColor = when (data.type) {
        SnackbarType.SUCCESS -> SuccessGreenIcon
        SnackbarType.ERROR -> ErrorRedIcon
    }
    val icon = when (data.type) {
        SnackbarType.SUCCESS -> Icons.Rounded.CheckCircle
        SnackbarType.ERROR -> Icons.Rounded.ErrorOutline
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = backgroundColor,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = data.message,
                color = contentColor,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.weight(1f),
            )
        }
    }
}