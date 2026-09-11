package com.revapps.awady.ui.splash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.geometry.Offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.revapps.awady.R
import com.revapps.awady.util.SplashSoundManager
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Adapted from the same splash pattern used in the "نظام الطيبات" app:
 * full-bleed splash image (already fully composed/branded -- no text is
 * drawn over it here), a golden "rain" animation overlay, and a rotating
 * splash sound pulled from GitHub (see SplashSoundManager). isQuick skips
 * straight to home -- useful for e.g. a "returning user" fast path later.
 */
@Composable
fun SplashScreen(onNavigateToHome: () -> Unit, isQuick: Boolean = false) {
    val context = LocalContext.current
    var isVisible by remember { mutableStateOf(false) }

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 1500, easing = LinearEasing),
        label = "alpha",
    )

    LaunchedEffect(key1 = true) {
        isVisible = true
        if (isQuick) {
            onNavigateToHome()
        } else {
            SplashSoundManager.playSplashSound(context)
            SplashSoundManager.downloadSplashAudiosAsync(context) // fetch more for next time, in the background
            delay(4500) // time to see the splash + golden rain
            onNavigateToHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.splash),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(alpha = alpha),
        )

        GoldenRainOverlay(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(alpha = alpha),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 32.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Text(
                text = stringResource(R.string.powered_by_ai),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.5f * alpha),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private data class Drop(val x: Float, val yOffset: Float, val speed: Float, val length: Float, val alpha: Float)

@Composable
private fun GoldenRainOverlay(modifier: Modifier = Modifier) {
    var ticks by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { ticks = it }
        }
    }

    val drops = remember {
        List(150) {
            Drop(
                x = Random.nextFloat(),
                yOffset = Random.nextFloat(),
                speed = 0.05f + Random.nextFloat() * 0.1f,
                length = 20f + Random.nextFloat() * 40f,
                alpha = 0.4f + Random.nextFloat() * 0.6f,
            )
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val t = (ticks / 10_000_000L).toFloat()

        drops.forEach { drop ->
            val actualY = ((drop.yOffset * h) + t * drop.speed * h) % (h + drop.length) - drop.length
            val actualX = drop.x * w

            drawLine(
                color = Color(0xFFFFD700).copy(alpha = drop.alpha),
                start = Offset(actualX, actualY),
                end = Offset(actualX, actualY + drop.length),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
        }
    }
}
