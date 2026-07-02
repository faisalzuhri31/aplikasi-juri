package com.sarah.features.splash.content

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarah.uikit.ui.theme.Gold400
import com.sarah.uikit.ui.theme.Navy700
import com.sarah.uikit.ui.theme.Navy900

@Composable
internal fun SplashContent() {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue  = 0.92f,
        targetValue   = 1.08f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label         = "icon_scale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy900, Navy700))),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector        = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint               = Gold400,
                modifier           = Modifier.size(96.dp).scale(scale),
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text  = "JURI APP",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight    = FontWeight.ExtraBold,
                    letterSpacing = 6.sp,
                ),
                color = Color.White,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text  = "Sistem Penilaian Olahraga",
                style = MaterialTheme.typography.bodyMedium,
                color = Gold400.copy(alpha = 0.8f),
            )
        }
    }
}