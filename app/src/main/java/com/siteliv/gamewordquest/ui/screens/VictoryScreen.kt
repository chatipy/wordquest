package com.siteliv.gamewordquest.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siteliv.gamewordquest.R
import com.siteliv.gamewordquest.ui.theme.BackgroundDark
import com.siteliv.gamewordquest.ui.theme.BlueAccent
import com.siteliv.gamewordquest.ui.theme.GlassBorder
import com.siteliv.gamewordquest.ui.theme.GlassSurface
import com.siteliv.gamewordquest.ui.theme.NeonGreen
import com.siteliv.gamewordquest.ui.theme.NeonGreenDark
import com.siteliv.gamewordquest.ui.theme.TextMuted
import com.siteliv.gamewordquest.ui.theme.TextPrimary
import com.siteliv.gamewordquest.ui.theme.TextSecondary
import com.siteliv.gamewordquest.ui.theme.YellowGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VictoryScreen(
    level: Int,
    coinsEarned: Int,
    xpBonus: Int,
    foundWords: List<String>,
    onNext: () -> Unit,
    onBragBonus: () -> Unit
) {
    BackHandler(onBack = onNext)

    val context = LocalContext.current
    var showStars by remember { mutableIntStateOf(0) }
    var bragClaimed by remember { mutableStateOf(false) }

    val coinAnim = remember { Animatable(0f) }
    val xpAnim = remember { Animatable(0f) }

    LaunchedEffect(level) {
        launch {
            delay(250L)
            showStars = 1
            delay(250L)
            showStars = 2
            delay(250L)
            showStars = 3
        }
        launch {
            delay(450L)
            coinAnim.animateTo(
                targetValue = coinsEarned.toFloat(),
                animationSpec = tween(1400, easing = FastOutSlowInEasing)
            )
        }
        launch {
            delay(850L)
            xpAnim.animateTo(
                targetValue = xpBonus.toFloat(),
                animationSpec = tween(1400, easing = FastOutSlowInEasing)
            )
        }
    }

    val spinTransition = rememberInfiniteTransition(label = "victorySunburst")
    val sunburstAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(20000, easing = LinearEasing)),
        label = "sunburstAngle"
    )

    val displayCoins = coinAnim.value.toInt()
    val displayXp = xpAnim.value.toInt()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark.copy(alpha = 0.96f))
    ) {
        // Rotating neon sunburst background
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .rotate(sunburstAngle)
        ) {
            val rayCount = 12
            val sweep = 15f
            val diameter = size.maxDimension * 1.4f
            val topLeft = Offset((size.width - diameter) / 2f, (size.height * 0.25f) - diameter / 2f)
            for (i in 0 until rayCount) {
                drawArc(
                    color = NeonGreen.copy(alpha = 0.08f),
                    startAngle = i * 30f,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = Size(diameter, diameter)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // 3 Staggered Animated Stars
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(84.dp)
            ) {
                VictoryStar(visible = showStars >= 1, sizeDp = 50, tilt = -12f)
                VictoryStar(visible = showStars >= 2, sizeDp = 72, tilt = 0f)
                VictoryStar(visible = showStars >= 3, sizeDp = 50, tilt = 12f)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Level $level",
                color = TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.label_clear),
                color = NeonGreen,
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = CircleShape,
                color = NeonGreen.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.55f))
            ) {
                Text(
                    text = stringResource(R.string.label_awesome_job),
                    color = NeonGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.6.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Rewards Glass Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(28.dp))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RewardStatBox(
                        icon = Icons.Rounded.MonetizationOn,
                        iconTint = YellowGold,
                        value = "+$displayCoins",
                        label = stringResource(R.string.label_coins_earned),
                        iconDesc = stringResource(R.string.cd_coins),
                        modifier = Modifier.weight(1f)
                    )
                    RewardStatBox(
                        icon = Icons.Rounded.Bolt,
                        iconTint = BlueAccent,
                        value = "+$displayXp",
                        label = stringResource(R.string.label_xp_bonus),
                        iconDesc = stringResource(R.string.cd_xp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.label_level_format, level),
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = stringResource(R.string.label_level_format, level + 1),
                        color = NeonGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val xpFill = if (displayXp > 0) {
                    (0.30f + (displayXp.toFloat() / xpBonus.coerceAtLeast(1)) * 0.55f).coerceIn(0.30f, 1f)
                } else 0.30f

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.dp, GlassBorder, CircleShape)
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(xpFill)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(NeonGreenDark, NeonGreen)))
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (displayXp == xpBonus) {
                        stringResource(R.string.label_ready_next_rank)
                    } else {
                        stringResource(R.string.label_filling_up)
                    },
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Words Mastered Section
            Text(
                text = stringResource(R.string.label_words_mastered),
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                foundWords.forEach { word ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GlassSurface,
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Text(
                            text = word,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(22.dp))

            // Continue Button
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen,
                    contentColor = BackgroundDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("victory_continue_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.label_continue),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Brag to Friends (Android Share Sheet +50 coins)
            val shareBody = stringResource(R.string.share_victory_text, level, foundWords.size)
            Surface(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareBody)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Victory"))
                    if (!bragClaimed) {
                        bragClaimed = true
                        onBragBonus()
                    }
                },
                shape = RoundedCornerShape(18.dp),
                color = GlassSurface,
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("victory_share_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share),
                        tint = BlueAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.label_brag_to_friends),
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    if (!bragClaimed) {
                        Surface(
                            shape = CircleShape,
                            color = YellowGold.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, YellowGold.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "+50 🪙",
                                color = YellowGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun VictoryStar(
    visible: Boolean,
    sizeDp: Int,
    tilt: Float
) {
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.4f,
        animationSpec = spring(dampingRatio = 0.45f),
        label = "starScale"
    )
    Icon(
        imageVector = Icons.Rounded.Star,
        contentDescription = stringResource(R.string.cd_star),
        tint = if (visible) YellowGold else Color.Gray.copy(alpha = 0.3f),
        modifier = Modifier
            .size(sizeDp.dp)
            .rotate(tilt)
            .scale(scale)
    )
}

@Composable
private fun RewardStatBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    iconDesc: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.25f))
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = iconDesc,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = value,
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
    }
}
