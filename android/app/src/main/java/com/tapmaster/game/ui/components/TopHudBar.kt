package com.tapmaster.game.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapmaster.game.game.GamePhase
import com.tapmaster.game.game.GameUiState
import com.tapmaster.game.ui.theme.TapMasterColors

@Composable
fun TopHudBar(
    uiState: GameUiState,
    onRestart: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(TapMasterColors.HeaderBackground)
            .statusBarsPadding(),
    ) {
        if (uiState.phase == GamePhase.PLAYING) {
            PlayingHeaderContent(
                uiState = uiState,
                onRestart = onRestart,
                onToggleMute = onToggleMute,
            )
        } else {
            IdleHeaderContent(
                muted = uiState.muted,
                onToggleMute = onToggleMute,
            )
        }

        if (uiState.phase == GamePhase.PLAYING) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(TapMasterColors.TrackSurface),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            scaleX = uiState.timerRatio.coerceIn(0f, 1f)
                        }
                        .background(
                            if (uiState.isUrgent) TapMasterColors.Coral else TapMasterColors.SkyProgress,
                        ),
                )
            }
        } else {
            HorizontalDivider(
                thickness = 1.dp,
                color = TapMasterColors.Hairline,
            )
        }
    }
}

@Composable
private fun IdleHeaderContent(
    muted: Boolean,
    onToggleMute: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "TAP MASTER",
            color = TapMasterColors.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.36).sp,
            maxLines = 1,
        )
        MuteButton(muted = muted, onClick = onToggleMute)
    }
}

@Composable
private fun PlayingHeaderContent(
    uiState: GameUiState,
    onRestart: () -> Unit,
    onToggleMute: () -> Unit,
) {
    val isUrgent = uiState.isUrgent
    val pulseScale = if (isUrgent) {
        val transition = rememberInfiniteTransition(label = "urgentPulse")
        val animated by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 325, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "urgentScale",
        )
        animated
    } else {
        1f
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Live Score Counter + Streak
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = uiState.score.toString(),
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 26.sp,
                        color = TapMasterColors.TextPrimary,
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Score",
                    color = TapMasterColors.TextSlate400,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 2.dp),
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            val (subtitleText, subtitleColor) = when {
                uiState.streak >= 5 -> "${uiState.streak} streak · +2 pts" to TapMasterColors.AmberText
                uiState.streak >= 2 -> "${uiState.streak} streak" to TapMasterColors.SkyStreak
                else -> "Best ${uiState.currentBest}" to TapMasterColors.TextSlate400
            }
            Text(
                text = subtitleText,
                style = TextStyle(
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = if (uiState.streak >= 5) FontWeight.SemiBold else FontWeight.Medium,
                    color = subtitleColor,
                    fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
            )
        }

        // 30-second Countdown Timer
        Column(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                }
                .semantics {
                    contentDescription = "${uiState.formattedTime} seconds remaining"
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (isUrgent) {
                    AlertCircleIcon(
                        color = TapMasterColors.UrgentRed,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = "${uiState.formattedTime}s",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 26.sp,
                        color = if (isUrgent) TapMasterColors.UrgentRed else TapMasterColors.TextPrimary,
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isUrgent) "Final seconds" else "Time left",
                color = if (isUrgent) TapMasterColors.UrgentLabel else TapMasterColors.TextSlate400,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
        }

        // Restart & Mute buttons
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HudIconButton(
                contentDescription = "Restart round",
                onClick = onRestart,
            ) {
                RestartIcon(
                    color = TapMasterColors.TextSlate300,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            MuteButton(muted = uiState.muted, onClick = onToggleMute)
        }
    }
}

@Composable
private fun MuteButton(
    muted: Boolean,
    onClick: () -> Unit,
) {
    HudIconButton(
        contentDescription = if (muted) "Unmute sound" else "Mute sound",
        onClick = onClick,
    ) {
        VolumeIcon(
            muted = muted,
            color = if (muted) TapMasterColors.TextSlate400 else TapMasterColors.TextSlate300,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun HudIconButton(
    contentDescription: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = TapMasterColors.TextPrimary),
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
