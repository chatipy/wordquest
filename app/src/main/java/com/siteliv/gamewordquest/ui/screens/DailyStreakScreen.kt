package com.siteliv.gamewordquest.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siteliv.gamewordquest.R
import com.siteliv.gamewordquest.ui.theme.BackgroundDark
import com.siteliv.gamewordquest.ui.theme.GlassBorder
import com.siteliv.gamewordquest.ui.theme.GlassSurface
import com.siteliv.gamewordquest.ui.theme.NeonGreen
import com.siteliv.gamewordquest.ui.theme.TextMuted
import com.siteliv.gamewordquest.ui.theme.TextPrimary
import com.siteliv.gamewordquest.ui.theme.TextSecondary
import com.siteliv.gamewordquest.ui.theme.YellowGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class StreakDay(val day: Int, val reward: String)

private val StreakDays = listOf(
    StreakDay(1, "50"),
    StreakDay(2, "100"),
    StreakDay(3, "150"),
    StreakDay(4, "200"),
    StreakDay(5, "300"),
    StreakDay(6, "500")
)

@Composable
fun DailyStreakScreen(
    currentDay: Int,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    var isPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 1.05f else 1f,
        animationSpec = spring(dampingRatio = 0.45f),
        label = "claimScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark.copy(alpha = 0.98f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.label_daily_bonus),
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.label_seven_day_streak),
                color = TextPrimary,
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.label_streak_subtitle),
                color = NeonGreen,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 2 rows of 3 days
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StreakDays.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            val isActiveOrPast = item.day <= currentDay
                            val isCompleted = item.day < currentDay

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .alpha(if (isActiveOrPast) 1f else 0.5f)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(if (isActiveOrPast) NeonGreen.copy(alpha = 0.12f) else GlassSurface)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (isActiveOrPast) NeonGreen.copy(alpha = 0.55f) else GlassBorder,
                                        shape = RoundedCornerShape(22.dp)
                                    )
                                    .padding(vertical = 16.dp, horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "DAY ${item.day}",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.2.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.MonetizationOn,
                                        contentDescription = stringResource(R.string.cd_coins),
                                        tint = if (isActiveOrPast) YellowGold else TextMuted,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.reward,
                                        color = if (isActiveOrPast) TextPrimary else TextMuted,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }

                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = stringResource(R.string.cd_solved_word),
                                        tint = NeonGreen,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Day 7 Mystery Box Card
                val day7Unlocked = currentDay >= 7
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(if (day7Unlocked) NeonGreen.copy(alpha = 0.2f) else GlassSurface)
                        .border(
                            width = 1.5.dp,
                            color = if (day7Unlocked) NeonGreen else GlassBorder,
                            shape = RoundedCornerShape(28.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.label_ultimate_prize),
                            color = NeonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.4.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.label_mystery_box),
                            color = TextPrimary,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(NeonGreen.copy(alpha = 0.2f))
                            .border(1.5.dp, NeonGreen.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = stringResource(R.string.cd_gift),
                            tint = NeonGreen,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {
                    if (!isPressed) {
                        isPressed = true
                        scope.launch {
                            delay(500L)
                            onClaim()
                        }
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPressed) Color.White else NeonGreen,
                    contentColor = BackgroundDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .scale(buttonScale)
                    .testTag("claim_streak_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isPressed) {
                            stringResource(R.string.label_reward_claimed)
                        } else {
                            stringResource(R.string.label_claim_reward)
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.label_streak_resets),
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.4.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
