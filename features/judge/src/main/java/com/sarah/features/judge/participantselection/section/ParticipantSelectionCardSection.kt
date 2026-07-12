package com.sarah.features.judge.participantselection.section

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sarah.domain.model.Participant

@Composable
internal fun ParticipantSelectionCard(
    participant: Participant,
    isMine: Boolean,
    isClaimed: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = when {
        isMine -> Color(0xFFE8F5E9)
        isClaimed -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.surface
    }

    Card(
        onClick = onClick,
        enabled = !isClaimed,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isClaimed) 0.dp else 1.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = when {
                        isMine -> Color(0xFF2E7D32)
                        isClaimed -> MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f)
                        else -> MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(32.dp),
                )
                Column {
                    Text(
                        text = participant.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isClaimed && !isMine)
                            MaterialTheme.colorScheme.onSurface.copy(0.4f)
                        else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = participant.group,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            if (isClaimed) 0.4f else 1f
                        ),
                    )
                }
            }

            when {
                isMine -> Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Dipilih",
                    tint = Color(0xFF2E7D32),
                )

                isClaimed -> Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Sudah dipilih juri lain",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f),
                )

                else -> Text(
                    text = "Pilih",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}