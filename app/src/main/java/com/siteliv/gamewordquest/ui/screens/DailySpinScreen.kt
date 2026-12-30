package com.siteliv.gamewordquest.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siteliv.gamewordquest.R
import com.siteliv.gamewordquest.ui.theme.Slate800
import com.siteliv.gamewordquest.ui.theme.Slate900
import com.siteliv.gamewordquest.ui.theme.Slate950
import com.siteliv.gamewordquest.ui.theme.TextMuted
import com.siteliv.gamewordquest.ui.theme.TextPrimary
import com.siteliv.gamewordquest.ui.theme.YellowGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.random.Random

private val SpinWheelColors = listOf(
    Color(0xFFEF4444),
    Color(0xFF3B82F6),
    Color(0xFF10B981),
    Color(0xFFF59E0B),
    Color(0xFF8B5CF6),
    Color(0xFFEC4899),
    Color(0xFFF2CC0D),
    Color(0xFF6366F1)
)

@Composable
fun DailySpinScreen(
    coins: Int,
    onClose: () -> Unit,
    onWin: (Int) -> Unit
) {
    BackHandler(onBack = onClose)

    val scope = rememberCoroutineScope()
    val numberFmt = remember { NumberFormat.getNumberInstance(Locale.US) }
    var spinning by remember { mutableStateOf(false) }
    var showPrize by remember { mutableStateOf(false) }
    val rotation = remember { Animatable(0f) }

    fun startSpin() {
        if (spinning) return
        spinning = true
        showPrize = false
        scope.launch {
            val extra = 1800f + Random.nextInt(360).toFloat()
            rotation.animateTo(
                targetValue = rotation.value + extra,
                animationSpec = tween(
                    durationMillis = 3000,
                    easing = CubicBezierEasing(0.15f, 0f, 0.15f, 1f)
                )
            )
            spinning = false
            showPrize = true
            delay(1200L)
            onWin(250)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate950)
    ) {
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
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Slate800,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = stringResource(R.string.cd_coins),
                            tint = YellowGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = numberFmt.format(coins),
                            color = TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Slate800)
                        .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                        .testTag("daily_spin_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.label_daily_spin),
                color = TextPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = CircleShape,
                color = YellowGold.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, YellowGold.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = stringResource(R.string.cd_timer),
                        tint = YellowGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.label_next_free_spin),
                        color = YellowGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Spinning Wheel Container
            Box(
                modifier = Modifier.size(290.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer ring
                Box(
                    modifier = Modifier
                        .size(286.dp)
                        .clip(CircleShape)
                        .border(10.dp, Slate900, CircleShape)
                )

                // Rotating wheel canvas
                Box(
                    modifier = Modifier
                        .size(264.dp)
                        .rotate(rotation.value)
                        .clip(CircleShape)
                        .border(10.dp, Slate800, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sweep = 360f / SpinWheelColors.size
                        SpinWheelColors.forEachIndexed { index, color ->
                            drawArc(
                                color = color,
                                startAngle = index * sweep - 90f,
                                sweepAngle = sweep,
                                useCenter = true,
                                size = Size(size.width, size.height)
                            )
                        }
                        // Segment divider lines
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        for (i in SpinWheelColors.indices) {
                            val angleRad = Math.toRadians((i * sweep - 90.0))
                            val end = Offset(
                                x = center.x + (radius * kotlin.math.cos(angleRad)).toFloat(),
                                y = center.y + (radius * kotlin.math.sin(angleRad)).toFloat()
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.25f),
                                start = center,
                                end = end,
                                strokeWidth = 3f
                            )
                        }
                    }

                    // Center star hub
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .shadow(16.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Slate900)
                            .border(4.dp, YellowGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = stringResource(R.string.cd_spin_star),
                            tint = YellowGold,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Top Pointer Triangle
                Canvas(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-8).dp)
                        .size(width = 34.dp, height = 38.dp)
                ) {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width / 2f, size.height)
                        close()
                    }
                    drawPath(path, Color.White)
                }

                // Prize notification overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = showPrize,
                    enter = fadeIn() + scaleIn(initialScale = 0.7f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        shadowElevation = 24.dp
                    ) {
                        Text(
                            text = "+250 🪙",
                            color = Slate950,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = ::startSpin,
                enabled = !spinning,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = YellowGold,
                    contentColor = Slate950,
                    disabledContainerColor = Slate800,
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .testTag("spin_now_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (spinning) stringResource(R.string.label_spinning) else stringResource(R.string.label_spin_now),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Icon(
                        imageVector = Icons.Rounded.RotateRight,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.label_guaranteed_win),
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
