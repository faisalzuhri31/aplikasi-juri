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
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCompleted) 0.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isCompleted) 0.5f else 1f),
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
                    tint = if (isCompleted)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
                Text(
                    text = cabang.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isCompleted)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else Color.Unspecified,
                )
            }

            Button(
                onClick = onReadyClick,
                enabled = isSubmitted || isCompleted || (!isCurrentUserReady && !isLoading),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isCompleted -> MaterialTheme.colorScheme.surfaceVariant
                        isSubmitted -> Color(0xFF1976D2)
                        isCurrentUserReady -> Color(0xFF2E7D32)
                        else -> MaterialTheme.colorScheme.primary
                    },
                    disabledContainerColor = when {
                        isCompleted -> MaterialTheme.colorScheme.surfaceVariant
                        isSubmitted -> Color(0xFF1976D2)
                        isCurrentUserReady -> Color(0xFF2E7D32)
                        else -> MaterialTheme.colorScheme.onSurface.copy(0.12f)
                    },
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
                        imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.HowToReg,
                        contentDescription = null,
                        tint = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(end = 4.dp),
                    )
                    Text(
                        text = when {
                            isCompleted -> "Selesai"
                            isSubmitted -> "Lihat"
                            isCurrentUserReady -> "Ready ($readyCount/$REQUIRED_JUDGE_COUNT)"
                            else -> "Siap ($readyCount/$REQUIRED_JUDGE_COUNT)"
                        },
                        color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                    )
                }
            }
        }
    }
}
