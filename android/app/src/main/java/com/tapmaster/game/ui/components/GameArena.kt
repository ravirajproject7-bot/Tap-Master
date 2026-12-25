package com.tapmaster.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapmaster.game.game.GameConstants
import com.tapmaster.game.game.GameUiState
import com.tapmaster.game.game.TargetKind
import com.tapmaster.game.ui.theme.TapMasterColors
import kotlin.math.pow

@Composable
fun GameArena(
    uiState: GameUiState,
    onArenaSized: (widthPx: Float, heightPx: Float, density: Float) -> Unit,
    onTapDown: (xPx: Float, yPx: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val latestOnTapDown by rememberUpdatedState(onTapDown)
    val latestOnArenaSized by rememberUpdatedState(onArenaSized)
    val nowMs = uiState.frameNowMs

    Box(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .semantics { contentDescription = "TAP MASTER game arena" }
            .onSizeChanged { size ->
                if (size.width > 0 && size.height > 0) {
                    latestOnArenaSized(size.width.toFloat(), size.height.toFloat(), density)
                }
            }
            .pointerInput(Unit) {
                // Instant zero-latency multi-touch down detection (matches web onPointerDown)
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        for (change in event.changes) {
                            if (change.changedToDownIgnoreConsumed()) {
                                change.consume()
                                latestOnTapDown(change.position.x, change.position.y)
                            }
                        }
                    }
                }
            },
    ) {
        // Subtle miss flash overlay
        val flashStart = uiState.missFlashAtMs
        if (flashStart != null) {
            val t = ((nowMs - flashStart).toFloat() / GameConstants.MISS_FLASH_DURATION_MS.toFloat())
                .coerceIn(0f, 1f)
            val alpha = 0.28f * (1f - easeOutQuad(t))
            if (alpha > 0.001f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(TapMasterColors.MissFlashRed.copy(alpha = alpha)),
                )
            }
        }

        // High-refresh Canvas for target disc, radial draining ring, ripples, and burst particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            // 1. Active target + draining radial ring
            val target = uiState.activeTarget
            if (target != null) {
                val ageMs = (nowMs - target.spawnedAtMs).coerceAtLeast(0L)
                val drainProgress = (ageMs.toFloat() / target.lifetimeMs.toFloat()).coerceIn(0f, 1f)
                val popProgress = (ageMs.toFloat() / GameConstants.TARGET_POP_IN_MS.toFloat()).coerceIn(0f, 1f)
                val popScale = popInScale(popProgress)
                val center = Offset(target.xPx, target.yPx)

                // Radial countdown ring
                val ringRadius = target.sizePx / 2f + 4.dp.toPx()
                val ringTrackStroke = 3.dp.toPx()
                val ringActiveStroke = 3.25.dp.toPx()
                val ringSize = Size(ringRadius * 2f, ringRadius * 2f)
                val ringTopLeft = Offset(center.x - ringRadius, center.y - ringRadius)

                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = ringTrackStroke),
                )
                drawArc(
                    color = Color(target.palette.ringHex),
                    startAngle = -90f,
                    sweepAngle = 360f * (1f - drainProgress),
                    useCenter = false,
                    topLeft = ringTopLeft,
                    size = ringSize,
                    style = Stroke(width = ringActiveStroke, cap = StrokeCap.Round),
                )

                // Soft grounded shadow under target disc
                val outerRadius = (target.sizePx / 2f) * popScale
                if (outerRadius > 0.5f) {
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.32f * popProgress),
                        radius = outerRadius * 1.04f,
                        center = Offset(center.x, center.y + 4.dp.toPx()),
                    )

                    // Concentric arcade target disc
                    drawCircle(
                        color = Color(target.palette.outerHex),
                        radius = outerRadius,
                        center = center,
                    )
                    drawCircle(
                        color = Color(target.palette.middleHex),
                        radius = outerRadius * 0.68f,
                        center = center,
                    )
                    drawCircle(
                        color = Color(target.palette.coreHex),
                        radius = outerRadius * 0.40f,
                        center = center,
                    )

                    if (target.kind == TargetKind.BONUS) {
                        val starOuter = maxOf(6.dp.toPx(), outerRadius * 0.24f)
                        drawStarShape(
                            center = center,
                            outerRadius = starOuter,
                            innerRadius = starOuter * 0.46f,
                            color = Color.White,
                        )
                    } else {
                        drawCircle(
                            color = Color.White,
                            radius = maxOf(3.dp.toPx(), outerRadius * 0.14f),
                            center = center,
                        )
                    }
                }
            }

            // 2. Expanding ripple rings (hit & miss)
            for (ripple in uiState.ripples) {
                val t = ((nowMs - ripple.createdAtMs).toFloat() / ripple.durationMs.toFloat())
                    .coerceIn(0f, 1f)
                val eased = easeOutExpo(t)
                val scale = 0.45f + (2.1f - 0.45f) * eased
                val alpha = 0.9f * (1f - eased)
                if (alpha > 0.01f) {
                    drawCircle(
                        color = Color(ripple.colorHex).copy(alpha = alpha),
                        radius = (ripple.baseSizePx / 2f) * scale,
                        center = Offset(ripple.xPx, ripple.yPx),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
            }

            // 3. Flying burst particles
            for (particle in uiState.particles) {
                val t = ((nowMs - particle.createdAtMs).toFloat() / particle.durationMs.toFloat())
                    .coerceIn(0f, 1f)
                val eased = easeOutExpo(t)
                val alpha = 1f - eased
                val scale = 1f - 0.8f * eased
                if (alpha > 0.01f) {
                    drawCircle(
                        color = Color(particle.colorHex).copy(alpha = alpha),
                        radius = (particle.sizePx / 2f) * scale,
                        center = Offset(
                            x = particle.xPx + particle.dxPx * eased,
                            y = particle.yPx + particle.dyPx * eased,
                        ),
                    )
                }
            }
        }

        // 4. Floating score popups (+1 / +2 / +3)
        for (popup in uiState.floatingScores) {
            val t = ((nowMs - popup.createdAtMs).toFloat() / popup.durationMs.toFloat())
                .coerceIn(0f, 1f)
            val eased = easeOutExpo(t)
            val scale = when {
                t < 0.2f -> 0.85f + (1.08f - 0.85f) * (t / 0.2f)
                else -> 1.08f - (1.08f - 0.95f) * ((t - 0.2f) / 0.8f)
            }
            val alpha = if (t < 0.2f) 1f else 1f - ((t - 0.2f) / 0.8f)

            Box(
                modifier = Modifier
                    .width(64.dp)
                    .graphicsLayer {
                        val risePx = 54.dp.toPx() * eased
                        translationX = popup.xPx - 32.dp.toPx()
                        translationY = popup.yPx - risePx - 14.dp.toPx()
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = popup.label,
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color(popup.colorHex),
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.65f),
                            offset = Offset(0f, 4f),
                            blurRadius = 10f,
                        ),
                    ),
                )
            }
        }
    }
}

private fun popInScale(t: Float): Float {
    return if (t < 0.7f) {
        val local = t / 0.7f
        0.35f + (1.08f - 0.35f) * easeOutQuad(local)
    } else {
        val local = (t - 0.7f) / 0.3f
        1.08f - 0.08f * local
    }
}

private fun easeOutQuad(t: Float): Float = 1f - (1f - t) * (1f - t)

private fun easeOutExpo(t: Float): Float {
    return if (t >= 1f) 1f else 1f - 2f.pow(-10f * t)
}
