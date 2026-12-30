package com.siteliv.gamewordquest.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siteliv.gamewordquest.R
import com.siteliv.gamewordquest.ui.theme.BackgroundDark
import com.siteliv.gamewordquest.ui.theme.GlassBorder
import com.siteliv.gamewordquest.ui.theme.GlassSurface
import com.siteliv.gamewordquest.ui.theme.NeonGreen
import com.siteliv.gamewordquest.ui.theme.RoseAccent
import com.siteliv.gamewordquest.ui.theme.TextMuted
import com.siteliv.gamewordquest.ui.theme.TextPrimary

@Composable
fun WordGrid(
    targetWords: List<String>,
    solvedWords: List<String>,
    activeWord: String,
    timeLeft: Int,
    modifier: Modifier = Modifier
) {
    val sortedWords = remember(targetWords) { targetWords.sortedBy { it.length } }
    val isLowTime = timeLeft < 10

    val pulseTransition = rememberInfiniteTransition(label = "gridPulse")
    val activePulseScale by pulseTransition.animateFloat(
        initialValue = 1.04f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "activeTilePulse"
    )
    val lowTimeAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lowTimeAlpha"
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val wordCount = sortedWords.size.coerceAtLeast(1)
        val maxWordLen = sortedWords.maxOfOrNull { it.length } ?: 3

        val verticalGap = if (wordCount > 7) 4.dp else 7.dp
        val maxTileByHeight = ((maxHeight - verticalGap * (wordCount - 1)) / wordCount).coerceIn(22.dp, 44.dp)
        val maxTileByWidth = ((maxWidth - 76.dp - (4.dp * maxWordLen)) / maxWordLen).coerceIn(22.dp, 44.dp)
        val tileSize = minOf(maxTileByHeight, maxTileByWidth)
        val tileFontSize = (tileSize.value * 0.50f).coerceIn(12f, 22f).sp
        val badgeHeight = tileSize.coerceIn(24.dp, 38.dp)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(verticalGap, Alignment.CenterVertically)
        ) {
            sortedWords.forEach { word ->
                val isSolved = word in solvedWords
                val isPreviewed = !isSolved && activeWord.isNotEmpty() && word.startsWith(activeWord)
                val rowScale by animateFloatAsState(
                    targetValue = if (isSolved) 1.02f else 1f,
                    animationSpec = spring(dampingRatio = 0.6f),
                    label = "rowScale"
                )

                Row(
                    modifier = Modifier.scale(rowScale),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        word.forEachIndexed { index, ch ->
                            val isCurrentActiveChar = isPreviewed && index == activeWord.length - 1
                            val isPartOfTrail = isPreviewed && index < activeWord.length

                            val bgColor by animateColorAsState(
                                targetValue = when {
                                    isSolved -> NeonGreen
                                    isCurrentActiveChar -> NeonGreen
                                    isPartOfTrail -> NeonGreen.copy(alpha = 0.38f)
                                    else -> Color.White.copy(alpha = 0.07f)
                                },
                                animationSpec = tween(220),
                                label = "tileBg"
                            )
                            val borderColor by animateColorAsState(
                                targetValue = when {
                                    isSolved -> NeonGreen
                                    isCurrentActiveChar -> Color.White
                                    isPartOfTrail -> NeonGreen
                                    else -> GlassBorder
                                },
                                animationSpec = tween(220),
                                label = "tileBorder"
                            )
                            val textColor = when {
                                isSolved || isCurrentActiveChar -> BackgroundDark
                                isPartOfTrail -> TextPrimary
                                else -> Color.Transparent
                            }

                            val tileScale = when {
                                isCurrentActiveChar -> activePulseScale
                                isPartOfTrail -> 1.06f
                                isSolved -> 1.0f
                                else -> 0.96f
                            }

                            Box(
                                modifier = Modifier
                                    .scale(tileScale)
                                    .size(tileSize)
                                    .then(
                                        if (isSolved || isCurrentActiveChar) {
                                            Modifier.shadow(
                                                elevation = 10.dp,
                                                shape = RoundedCornerShape(8.dp),
                                                ambientColor = NeonGreen,
                                                spotColor = NeonGreen
                                            )
                                        } else Modifier
                                    )
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bgColor)
                                    .border(1.5.dp, borderColor, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSolved || isPartOfTrail) {
                                    Text(
                                        text = ch.toString(),
                                        color = textColor,
                                        fontSize = tileFontSize,
                                        fontWeight = FontWeight.Black,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }

                    // Per-word status badge
                    val badgeBg = when {
                        isSolved -> NeonGreen.copy(alpha = 0.2f)
                        isLowTime -> RoseAccent.copy(alpha = 0.2f * lowTimeAlpha)
                        else -> GlassSurface
                    }
                    val badgeBorder = when {
                        isSolved -> NeonGreen
                        isLowTime -> RoseAccent
                        else -> GlassBorder
                    }

                    Box(
                        modifier = Modifier
                            .widthIn(min = 44.dp)
                            .height(badgeHeight)
                            .clip(RoundedCornerShape(10.dp))
                            .background(badgeBg)
                            .border(1.5.dp, badgeBorder, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSolved) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = stringResource(R.string.cd_solved_word),
                                tint = NeonGreen,
                                modifier = Modifier.size((badgeHeight.value * 0.56f).dp)
                            )
                        } else {
                            Text(
                                text = "${timeLeft}s",
                                color = if (isLowTime) RoseAccent else TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}
