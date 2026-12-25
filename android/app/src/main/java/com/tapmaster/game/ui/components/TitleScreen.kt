package com.tapmaster.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapmaster.game.game.Difficulty
import com.tapmaster.game.game.GameConstants
import com.tapmaster.game.ui.theme.TapMasterColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TitleScreen(
    difficulty: Difficulty,
    bestScore: Int,
    onSelectDifficulty: (Difficulty) -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeConfig = GameConstants.configFor(difficulty)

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
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Geometric concentric arcade emblem
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .shadow(
                        elevation = 22.dp,
                        shape = CircleShape,
                        ambientColor = Color(0x57FF5A36),
                        spotColor = Color(0x57FF5A36),
                    )
                    .clip(CircleShape)
                    .background(TapMasterColors.Coral),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(TapMasterColors.TextOffWhite),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(TapMasterColors.Background),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(TapMasterColors.AmberGold),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "TAP MASTER",
                color = TapMasterColors.TextPrimary,
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 48.sp,
                letterSpacing = (-1.4).sp,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Tap every colorful target before the 30-second clock hits zero.",
                color = TapMasterColors.TextSlate300,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 310.dp),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Quiet rule summary (wraps smoothly on narrow screens)
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "30s round",
                    color = TapMasterColors.TextSlate400,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "  ·  ",
                    color = TapMasterColors.TextSlate400,
                    fontSize = 12.sp,
                )
                Text(
                    text = "5+ streak scores +2",
                    color = TapMasterColors.TextSlate400,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "  ·  ",
                    color = TapMasterColors.TextSlate400,
                    fontSize = 12.sp,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StarIcon(
                        color = TapMasterColors.AmberText,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Gold scores +3",
                        color = TapMasterColors.AmberText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Difficulty segmented control
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TapMasterColors.SubtleSurface)
                    .border(
                        width = 1.dp,
                        color = TapMasterColors.Hairline,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                GameConstants.DIFFICULTY_ORDER.forEach { mode ->
                    val config = GameConstants.configFor(mode)
                    val isSelected = mode == difficulty
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) TapMasterColors.TextPrimary else Color.Transparent,
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.RadioButton,
                                onClick = { onSelectDifficulty(mode) },
                            )
                            .semantics { selected = isSelected },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = config.label,
                            color = if (isSelected) TapMasterColors.Background else TapMasterColors.TextSlate300,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val metaLine = if (bestScore > 0) {
                "${activeConfig.description}  ·  Best $bestScore"
            } else {
                activeConfig.description
            }
            Text(
                text = metaLine,
                style = TextStyle(
                    fontSize = 12.sp,
                    color = TapMasterColors.TextSlate400,
                    fontFeatureSettings = "tnum",
                ),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = Color(0x61FF5A36),
                        spotColor = Color(0x61FF5A36),
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TapMasterColors.Coral,
                    contentColor = TapMasterColors.TextPrimary,
                ),
            ) {
                PlayIcon(
                    color = TapMasterColors.TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Start Game",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
