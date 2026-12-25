package com.tapmaster.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapmaster.game.game.Difficulty
import com.tapmaster.game.game.GameConstants
import com.tapmaster.game.game.RoundStats
import com.tapmaster.game.ui.theme.TapMasterColors

@Composable
fun GameOverScreen(
    difficulty: Difficulty,
    stats: RoundStats,
    bestScore: Int,
    onRestart: () -> Unit,
    onChangeDifficulty: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val difficultyLabel = GameConstants.configFor(difficulty).label

    Box(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 384.dp)
                .shadow(
                    elevation = 28.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = Color.Black,
                    spotColor = Color.Black,
                )
                .clip(RoundedCornerShape(16.dp))
                .background(TapMasterColors.CardSurface)
                .border(
                    width = 1.dp,
                    color = TapMasterColors.CardBorder,
                    shape = RoundedCornerShape(16.dp),
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Time's Up · $difficultyLabel",
                color = TapMasterColors.TextSlate300,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stats.score.toString(),
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 60.sp,
                    lineHeight = 60.sp,
                    color = TapMasterColors.TextPrimary,
                    fontFeatureSettings = "tnum",
                ),
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Final Score",
                color = TapMasterColors.TextSlate400,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (stats.isNewBest) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TrophyIcon(
                        color = TapMasterColors.AmberText,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "New Best Record",
                        color = TapMasterColors.AmberText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Best Score: ",
                        color = TapMasterColors.TextSlate400,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = bestScore.toString(),
                        style = TextStyle(
                            color = TapMasterColors.TextSlate200,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2x2 hairline tabular stat grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TapMasterColors.SubtleSurfaceAlt)
                    .border(
                        width = 1.dp,
                        color = TapMasterColors.CardBorder,
                        shape = RoundedCornerShape(12.dp),
                    ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatCell(
                        value = stats.hits.toString(),
                        label = "Targets Hit",
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDivider(
                        modifier = Modifier.height(68.dp),
                        thickness = 1.dp,
                        color = TapMasterColors.CardBorder,
                    )
                    StatCell(
                        value = "${stats.accuracyPercent}%",
                        label = "Accuracy",
                        modifier = Modifier.weight(1f),
                    )
                }
                HorizontalDivider(
                    thickness = 1.dp,
                    color = TapMasterColors.CardBorder,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatCell(
                        value = stats.bestStreak.toString(),
                        label = "Best Streak",
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDivider(
                        modifier = Modifier.height(68.dp),
                        thickness = 1.dp,
                        color = TapMasterColors.CardBorder,
                    )
                    StatCell(
                        value = stats.avgReactionMs?.let { "${it}ms" } ?: "—",
                        label = "Avg Tap",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = Color(0x57FF5A36),
                        spotColor = Color(0x57FF5A36),
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TapMasterColors.Coral,
                    contentColor = TapMasterColors.TextPrimary,
                ),
            ) {
                RestartIcon(
                    color = TapMasterColors.TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Restart",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onChangeDifficulty,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = "Change Difficulty",
                    color = TapMasterColors.TextSlate300,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun StatCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TapMasterColors.TextPrimary,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = TapMasterColors.TextSlate400,
            fontSize = 12.sp,
            maxLines = 1,
        )
    }
}
