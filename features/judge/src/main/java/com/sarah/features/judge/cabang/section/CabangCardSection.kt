package com.sarah.features.judge.cabang.section

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.SportsGymnastics
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sarah.domain.constant.REQUIRED_JUDGE_COUNT
import com.sarah.domain.model.Cabang

@Composable
internal fun CabangCard(
    cabang: Cabang,
    isCurrentUserReady: Boolean,
    isSubmitted: Boolean,
    isCompleted: Boolean,
    readyCount: Int,
    isLoading: Boolean,
    onReadyClick: () -> Unit,
) {
    val buttonText = when {
        isCompleted || isSubmitted -> "Selesai"
        isCurrentUserReady -> "Ready ($readyCount/$REQUIRED_JUDGE_COUNT)"
        else -> "Siap ($readyCount/$REQUIRED_JUDGE_COUNT)"
    }
    val isEnabled = !isSubmitted && !isCompleted && !isLoading

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (!isEnabled)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (!isEnabled) 0.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isEnabled) 1f else 0.5f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsGymnastics,
                    contentDescription = null,
                    tint = if (!isEnabled)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
                Text(
                    text = cabang.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (!isEnabled)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else Color.Unspecified,
                )
            }

            Button(
                onClick = onReadyClick,
                enabled = isEnabled,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(0.12f),
                ),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = if (!isEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.HowToReg,
                        contentDescription = null,
                        tint = if (!isEnabled) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(end = 4.dp),
                    )
                    Text(
                        text = buttonText,
                        color = if (!isEnabled) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                    )
                }
            }
        }
    }
}
