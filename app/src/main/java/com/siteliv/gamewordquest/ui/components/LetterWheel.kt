package com.siteliv.gamewordquest.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siteliv.gamewordquest.R
import com.siteliv.gamewordquest.ui.theme.BackgroundDark
import com.siteliv.gamewordquest.ui.theme.GlassBorder
import com.siteliv.gamewordquest.ui.theme.GlassSurface
import com.siteliv.gamewordquest.ui.theme.NeonGreen
import com.siteliv.gamewordquest.ui.theme.Slate900
import com.siteliv.gamewordquest.ui.theme.TextPrimary
import com.siteliv.gamewordquest.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LetterWheel(
    initialLetters: List<String>,
    onWordComplete: (String) -> Unit,
    onWordUpdate: (String) -> Unit,
    onLetterTouch: () -> Unit,
    wheelSize: Dp = 228.dp,
    modifier: Modifier = Modifier
) {
    var letters by remember(initialLetters) { mutableStateOf(initialLetters) }
    var selectedIndices by remember(initialLetters) { mutableStateOf<List<Int>>(emptyList()) }
    var activeFingerPos by remember { mutableStateOf<Offset?>(null) }
    var isDragging by remember { mutableStateOf(false) }

    val latestOnWordComplete by rememberUpdatedState(onWordComplete)
    val latestOnWordUpdate by rememberUpdatedState(onWordUpdate)
    val latestOnLetterTouch by rememberUpdatedState(onLetterTouch)

    LaunchedEffect(initialLetters) {
        letters = initialLetters
        selectedIndices = emptyList()
        activeFingerPos = null
        isDragging = false
        latestOnWordUpdate("")
    }

    val density = LocalDensity.current
    val wheelPx = with(density) { wheelSize.toPx() }
    val centerPx = wheelPx / 2f
    val nodeSizeDp = if (letters.size >= 7) 50.dp else 56.dp
    val nodePx = with(density) { nodeSizeDp.toPx() }
    val nodeHalfPx = nodePx / 2f
    val radiusPx = (wheelPx / 2f) - nodeHalfPx - with(density) { 10.dp.toPx() }
    val hitRadiusPx = nodeHalfPx + with(density) { 14.dp.toPx() }

    fun nodeCenter(index: Int, total: Int): Offset {
        val angle = (index.toDouble() / total.coerceAtLeast(1)) * 2.0 * PI - PI / 2.0
        return Offset(
            x = (radiusPx * cos(angle)).toFloat() + centerPx,
            y = (radiusPx * sin(angle)).toFloat() + centerPx
        )
    }

    fun hitIndex(pos: Offset): Int {
        for (i in letters.indices) {
            val c = nodeCenter(i, letters.size)
            if (hypot(pos.x - c.x, pos.y - c.y) <= hitRadiusPx) {
                return i
            }
        }
        return -1
    }

    val currentWord = remember(selectedIndices, letters) {
        selectedIndices.mapNotNull { letters.getOrNull(it) }.joinToString("")
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Floating active word preview badge
        Box(
            modifier = Modifier.height(40.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = currentWord.isNotEmpty(),
                enter = fadeIn() + scaleIn(initialScale = 0.85f),
                exit = fadeOut() + scaleOut(targetScale = 0.85f)
            ) {
                Row(
                    modifier = Modifier
                        .shadow(16.dp, RoundedCornerShape(16.dp), ambientColor = NeonGreen, spotColor = NeonGreen)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BackgroundDark.copy(alpha = 0.9f))
                        .border(2.dp, NeonGreen, RoundedCornerShape(16.dp))
                        .padding(horizontal = 18.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    currentWord.forEach { ch ->
                        Text(
                            text = ch.toString(),
                            color = NeonGreen,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .size(width = 3.dp, height = 20.dp)
                            .clip(CircleShape)
                            .background(NeonGreen.copy(alpha = 0.65f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Interactive circular letter wheel
        Box(
            modifier = Modifier
                .size(wheelSize)
                .testTag("letter_wheel")
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.03f)
                        )
                    )
                )
                .border(1.5.dp, GlassBorder, CircleShape)
                .pointerInput(letters) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startHit = hitIndex(down.position)
                        if (startHit != -1) {
                            down.consume()
                            latestOnLetterTouch()
                            isDragging = false

                            val updated = when {
                                startHit !in selectedIndices -> selectedIndices + startHit
                                selectedIndices.lastOrNull() == startHit -> selectedIndices.dropLast(1)
                                else -> listOf(startHit)
                            }
                            selectedIndices = updated
                            activeFingerPos = down.position
                            latestOnWordUpdate(updated.map { letters[it] }.joinToString(""))

                            var pointerMovedBeyondStart = false
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    // Pointer released
                                    if (pointerMovedBeyondStart && selectedIndices.size > 1) {
                                        val finalWord = selectedIndices.map { letters[it] }.joinToString("")
                                        latestOnWordComplete(finalWord)
                                        selectedIndices = emptyList()
                                        latestOnWordUpdate("")
                                    }
                                    activeFingerPos = null
                                    isDragging = false
                                    break
                                }
                                change.consume()
                                val pos = change.position
                                activeFingerPos = pos
                                if (hypot(pos.x - down.position.x, pos.y - down.position.y) > 12f) {
                                    pointerMovedBeyondStart = true
                                    isDragging = true
                                }

                                val hit = hitIndex(pos)
                                if (hit != -1 && hit !in selectedIndices) {
                                    latestOnLetterTouch()
                                    val next = selectedIndices + hit
                                    selectedIndices = next
                                    latestOnWordUpdate(next.map { letters[it] }.joinToString(""))
                                } else if (
                                    hit != -1 &&
                                    selectedIndices.size >= 2 &&
                                    hit == selectedIndices[selectedIndices.size - 2]
                                ) {
                                    latestOnLetterTouch()
                                    val next = selectedIndices.dropLast(1)
                                    selectedIndices = next
                                    latestOnWordUpdate(next.map { letters[it] }.joinToString(""))
                                }
                            }
                        }
                    }
                }
        ) {
            // Connecting neon trail lines
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (selectedIndices.size >= 2) {
                    for (i in 1 until selectedIndices.size) {
                        val start = nodeCenter(selectedIndices[i - 1], letters.size)
                        val end = nodeCenter(selectedIndices[i], letters.size)
                        drawLine(
                            color = NeonGreen.copy(alpha = 0.35f),
                            start = start,
                            end = end,
                            strokeWidth = 32f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = NeonGreen.copy(alpha = 0.7f),
                            start = start,
                            end = end,
                            strokeWidth = 14f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.85f),
                            start = start,
                            end = end,
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                val lastIdx = selectedIndices.lastOrNull()
                val finger = activeFingerPos
                if (lastIdx != null && finger != null && isDragging) {
                    val start = nodeCenter(lastIdx, letters.size)
                    drawLine(
                        color = NeonGreen.copy(alpha = 0.25f),
                        start = start,
                        end = finger,
                        strokeWidth = 22f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = start,
                        end = finger,
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Letter Nodes
            letters.forEachIndexed { index, letter ->
                val center = nodeCenter(index, letters.size)
                val isSelected = index in selectedIndices
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.14f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f),
                    label = "nodeScale"
                )

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (center.x - nodeHalfPx).roundToInt(),
                                y = (center.y - nodeHalfPx).roundToInt()
                            )
                        }
                        .scale(scale)
                        .size(nodeSizeDp)
                        .then(
                            if (isSelected) {
                                Modifier.shadow(
                                    elevation = 16.dp,
                                    shape = CircleShape,
                                    ambientColor = NeonGreen,
                                    spotColor = NeonGreen
                                )
                            } else Modifier
                        )
                        .clip(CircleShape)
                        .background(if (isSelected) NeonGreen else Slate900)
                        .border(
                            width = 2.dp,
                            color = if (isSelected) NeonGreen else Color.White.copy(alpha = 0.22f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = letter,
                        color = if (isSelected) BackgroundDark else TextPrimary,
                        fontSize = if (letters.size >= 7) 24.sp else 28.sp,
                        fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Shuffle OR Clear/Submit tap-mode actions (48dp+ touch targets)
        Box(
            modifier = Modifier.height(52.dp),
            contentAlignment = Alignment.Center
        ) {
            if (selectedIndices.isEmpty()) {
                Surface(
                    onClick = {
                        latestOnLetterTouch()
                        letters = letters.shuffled()
                    },
                    shape = CircleShape,
                    color = GlassSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("shuffle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = stringResource(R.string.cd_shuffle),
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.label_shuffle),
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            latestOnLetterTouch()
                            selectedIndices = emptyList()
                            latestOnWordUpdate("")
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .testTag("clear_word_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_clear_selection),
                            tint = TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            latestOnLetterTouch()
                            val finalWord = selectedIndices.map { letters[it] }.joinToString("")
                            latestOnWordComplete(finalWord)
                            selectedIndices = emptyList()
                            latestOnWordUpdate("")
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .shadow(14.dp, CircleShape, ambientColor = NeonGreen, spotColor = NeonGreen)
                            .clip(CircleShape)
                            .background(NeonGreen.copy(alpha = 0.22f))
                            .border(2.dp, NeonGreen, CircleShape)
                            .testTag("submit_word_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = stringResource(R.string.cd_submit_word),
                            tint = NeonGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}
