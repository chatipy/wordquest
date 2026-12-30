package com.siteliv.gamewordquest.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siteliv.gamewordquest.R
import com.siteliv.gamewordquest.model.GameUiState
import com.siteliv.gamewordquest.model.GameView
import com.siteliv.gamewordquest.model.PopupTone
import com.siteliv.gamewordquest.ui.components.LetterWheel
import com.siteliv.gamewordquest.ui.components.WordGrid
import com.siteliv.gamewordquest.ui.theme.BackgroundDark
import com.siteliv.gamewordquest.ui.theme.CyanAccent
import com.siteliv.gamewordquest.ui.theme.GlassBorder
import com.siteliv.gamewordquest.ui.theme.GlassSurface
import com.siteliv.gamewordquest.ui.theme.NeonGreen
import com.siteliv.gamewordquest.ui.theme.OrangeLight
import com.siteliv.gamewordquest.ui.theme.PurpleAccent
import com.siteliv.gamewordquest.ui.theme.RoseAccent
import com.siteliv.gamewordquest.ui.theme.RoseBackgroundFlash
import com.siteliv.gamewordquest.ui.theme.RoseLight
import com.siteliv.gamewordquest.ui.theme.TextMuted
import com.siteliv.gamewordquest.ui.theme.TextPrimary
import com.siteliv.gamewordquest.ui.theme.TextSecondary
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MainGameScreen(
    uiState: GameUiState,
    onNavigate: (GameView) -> Unit,
    onWordComplete: (String) -> Unit,
    onWordUpdate: (String) -> Unit,
    onLetterTouch: () -> Unit,
    onRequestHint: () -> Unit,
    onRetryTimer: () -> Unit
) {
    val levelData = uiState.currentLevelData
    val numberFmt = remember { NumberFormat.getNumberInstance(Locale.US) }

    val bgColor by animateColorAsState(
        targetValue = if (uiState.isError) RoseBackgroundFlash else BackgroundDark,
        animationSpec = tween(260),
        label = "errorFlashBg"
    )

    // Shake animation on error
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(uiState.isError) {
        if (uiState.isError) {
            val sequence = listOf(-14f, 14f, -10f, 10f, -6f, 6f, 0f)
            for (target in sequence) {
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    val ambientTransition = rememberInfiniteTransition(label = "ambientOrbs")
    val orbPulse by ambientTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.16f,
        animationSpec = infiniteRepeatable(tween(3200), RepeatMode.Reverse),
        label = "orbAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // Ambient background glowing orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonGreen.copy(alpha = orbPulse), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.05f),
                    radius = size.width * 0.7f
                ),
                center = Offset(size.width * 0.15f, size.height * 0.05f),
                radius = size.width * 0.7f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CyanAccent.copy(alpha = orbPulse * 0.85f), Color.Transparent),
                    center = Offset(size.width * 0.9f, size.height * 0.92f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.9f, size.height * 0.92f),
                radius = size.width * 0.65f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PurpleAccent.copy(alpha = orbPulse * 0.75f), Color.Transparent),
                    center = Offset(size.width * 0.55f, size.height * 0.45f),
                    radius = size.width * 0.45f
                ),
                center = Offset(size.width * 0.55f, size.height * 0.45f),
                radius = size.width * 0.45f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { onNavigate(GameView.SETTINGS) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                                .testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_settings),
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Image(
                            painter = painterResource(R.drawable.wordquest_logo),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        )
                    }

                    // Level & Difficulty selector pill
                    val diffColor = levelData.difficulty.accentColor
                    Surface(
                        onClick = { onNavigate(GameView.DIFFICULTY_SELECT) },
                        shape = RoundedCornerShape(14.dp),
                        color = diffColor.copy(alpha = 0.18f),
                        border = BorderStroke(1.5.dp, diffColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("difficulty_pill")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.label_level_format, uiState.currentLevel),
                                color = TextSecondary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.6.sp
                            )
                            Text(
                                text = levelData.difficulty.name,
                                color = diffColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp
                            )
                        }
                    }

                    // Coins pill -> Daily Spin
                    Surface(
                        onClick = { onNavigate(GameView.DAILY_SPIN) },
                        shape = CircleShape,
                        color = NeonGreen.copy(alpha = 0.18f),
                        border = BorderStroke(1.5.dp, NeonGreen.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("coins_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = stringResource(R.string.cd_coins_daily_spin),
                                tint = NeonGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = numberFmt.format(uiState.coins),
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                // Level Progression Bar
                val progressFraction by animateFloatAsState(
                    targetValue = (uiState.solvedWords.size.toFloat() / levelData.words.size.coerceAtLeast(1)).coerceIn(0f, 1f),
                    animationSpec = tween(600),
                    label = "levelProgress"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.label_progress),
                        color = TextMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(9.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .border(1.dp, GlassBorder, CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressFraction)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(NeonGreen.copy(alpha = 0.75f), NeonGreen)
                                    )
                                )
                        )
                    }
                    Text(
                        text = "${uiState.solvedWords.size}/${levelData.words.size}",
                        color = NeonGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Timer Pill
            val isLowTime = uiState.timer < 10
            val timerFraction = (uiState.timer.toFloat() / levelData.baseTime.coerceAtLeast(1)).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .padding(top = 2.dp, bottom = 4.dp)
                    .height(34.dp)
                    .widthIn(min = 104.dp)
                    .clip(CircleShape)
                    .background(GlassSurface)
                    .border(1.dp, if (isLowTime) RoseAccent.copy(alpha = 0.6f) else GlassBorder, CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(timerFraction)
                            .background(
                                if (isLowTime) RoseAccent.copy(alpha = 0.25f) else NeonGreen.copy(alpha = 0.20f)
                            )
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = stringResource(R.string.cd_timer),
                        tint = if (isLowTime) RoseAccent else NeonGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${uiState.timer}s",
                        color = if (isLowTime) RoseLight else TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // Word Grid + Popups + Hint Toast
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                contentAlignment = Alignment.Center
            ) {
                WordGrid(
                    targetWords = levelData.words,
                    solvedWords = uiState.solvedWords,
                    activeWord = uiState.activeWord,
                    timeLeft = uiState.timer,
                    modifier = Modifier.fillMaxSize()
                )

                // Floating Popup Message & Active Combo Indicator
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedVisibility(
                        visible = uiState.popupMessage != null,
                        enter = fadeIn() + scaleIn(initialScale = 0.85f) + slideInVertically { 24 },
                        exit = fadeOut()
                    ) {
                        val popup = uiState.popupMessage
                        if (popup != null) {
                            val popupColor = when (popup.tone) {
                                PopupTone.COMBO -> OrangeLight
                                PopupTone.BONUS -> CyanAccent
                                PopupTone.PRIMARY -> NeonGreen
                            }
                            Surface(
                                shape = CircleShape,
                                color = BackgroundDark.copy(alpha = 0.88f),
                                border = BorderStroke(1.5.dp, popupColor.copy(alpha = 0.7f)),
                                shadowElevation = 12.dp
                            ) {
                                Text(
                                    text = popup.text,
                                    color = popupColor,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    if (uiState.combo > 1 && uiState.popupMessage == null) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, OrangeLight.copy(alpha = 0.45f)),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.label_combo_streak, uiState.combo),
                                color = OrangeLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // AI Hint Toast Card
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.hintText != null || uiState.isLoadingHint,
                    enter = fadeIn() + slideInVertically { 40 },
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, NeonGreen),
                        shadowElevation = 16.dp,
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uiState.isLoadingHint) {
                                CircularProgressIndicator(
                                    color = NeonGreen,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Thinking of a clever hint...",
                                    color = BackgroundDark,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                            } else {
                                Text(
                                    text = uiState.hintText.orEmpty(),
                                    color = BackgroundDark,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Interaction Area: Floating Side Actions + Letter Wheel
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                val dynamicWheelSize = if (maxWidth < 360.dp) 204.dp else 226.dp

                // Side action buttons flanking the wheel top
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onNavigate(GameView.LEADERBOARD) },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(GlassSurface)
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .testTag("side_leaderboard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Leaderboard,
                            contentDescription = stringResource(R.string.cd_leaderboard),
                            tint = TextPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    val canAffordHint = uiState.coins >= 100 && !uiState.isLoadingHint
                    IconButton(
                        onClick = onRequestHint,
                        enabled = canAffordHint,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                if (canAffordHint) NeonGreen.copy(alpha = 0.14f) else GlassSurface
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (canAffordHint) NeonGreen.copy(alpha = 0.65f) else GlassBorder,
                                shape = CircleShape
                            )
                            .testTag("hint_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = stringResource(R.string.cd_hint),
                            tint = if (canAffordHint) NeonGreen else TextMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                LetterWheel(
                    initialLetters = levelData.letters,
                    onWordComplete = onWordComplete,
                    onWordUpdate = onWordUpdate,
                    onLetterTouch = onLetterTouch,
                    wheelSize = dynamicWheelSize
                )
            }

            // Bottom Floating Glass Navigation Bar
            BottomGameNavigation(
                currentView = uiState.view,
                onNavigate = onNavigate,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // Time's Up Overlay
        AnimatedVisibility(
            visible = uiState.timer == 0 && uiState.view == GameView.MAIN,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundDark.copy(alpha = 0.92f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(32.dp)
                        .widthIn(max = 340.dp)
                        .clip(RoundedCornerShape(36.dp))
                        .background(RoseAccent.copy(alpha = 0.12f))
                        .border(1.5.dp, RoseAccent.copy(alpha = 0.35f), RoundedCornerShape(36.dp))
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TimerOff,
                        contentDescription = stringResource(R.string.cd_times_up),
                        tint = RoseAccent,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.label_times_up),
                        color = TextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(
                            R.string.label_times_up_desc,
                            levelData.difficulty.displayLabel.lowercase()
                        ),
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onRetryTimer,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = BackgroundDark
                        ),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("try_again_button")
                    ) {
                        Text(
                            text = stringResource(R.string.label_try_again),
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomGameNavigation(
    currentView: GameView,
    onNavigate: (GameView) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavIconItem(
                    icon = Icons.Rounded.Home,
                    contentDesc = stringResource(R.string.cd_nav_home),
                    selected = currentView == GameView.MAIN,
                    tag = "nav_home_button",
                    onClick = { onNavigate(GameView.MAIN) }
                )
                NavIconItem(
                    icon = Icons.Rounded.EmojiEvents,
                    contentDesc = stringResource(R.string.cd_nav_leaderboard),
                    selected = currentView == GameView.LEADERBOARD,
                    tag = "nav_leaderboard_button",
                    onClick = { onNavigate(GameView.LEADERBOARD) }
                )
                Spacer(modifier = Modifier.width(56.dp))
                NavIconItem(
                    icon = Icons.Rounded.CardGiftcard,
                    contentDesc = stringResource(R.string.cd_nav_daily_streak),
                    selected = currentView == GameView.DAILY_STREAK,
                    tag = "nav_streak_button",
                    onClick = { onNavigate(GameView.DAILY_STREAK) }
                )
                NavIconItem(
                    icon = Icons.Rounded.Tune,
                    contentDesc = stringResource(R.string.cd_nav_difficulty),
                    selected = currentView == GameView.DIFFICULTY_SELECT,
                    tag = "nav_difficulty_button",
                    onClick = { onNavigate(GameView.DIFFICULTY_SELECT) }
                )
            }
        }

        // Raised center Daily Spin button
        IconButton(
            onClick = { onNavigate(GameView.DAILY_SPIN) },
            modifier = Modifier
                .offset(y = (-14).dp)
                .size(58.dp)
                .shadow(18.dp, CircleShape, ambientColor = NeonGreen, spotColor = NeonGreen)
                .clip(CircleShape)
                .background(NeonGreen)
                .testTag("nav_daily_spin_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Casino,
                contentDescription = stringResource(R.string.cd_nav_daily_spin),
                tint = BackgroundDark,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun NavIconItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.15f else 1f,
        animationSpec = tween(200),
        label = "navScale"
    )
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = if (selected) NeonGreen else TextMuted,
            modifier = Modifier
                .size(26.dp)
                .scale(scale)
        )
    }
}
