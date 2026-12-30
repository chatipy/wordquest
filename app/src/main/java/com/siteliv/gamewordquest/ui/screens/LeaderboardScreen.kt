package com.siteliv.gamewordquest.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.siteliv.gamewordquest.R
import com.siteliv.gamewordquest.model.Player
import com.siteliv.gamewordquest.model.WordQuestData
import com.siteliv.gamewordquest.ui.theme.BackgroundDark
import com.siteliv.gamewordquest.ui.theme.GlassBorder
import com.siteliv.gamewordquest.ui.theme.GlassSurface
import com.siteliv.gamewordquest.ui.theme.NeonGreen
import com.siteliv.gamewordquest.ui.theme.Slate800
import com.siteliv.gamewordquest.ui.theme.TextMuted
import com.siteliv.gamewordquest.ui.theme.TextPrimary
import com.siteliv.gamewordquest.ui.theme.TextSecondary
import com.siteliv.gamewordquest.ui.theme.YellowGold
import java.text.NumberFormat
import java.util.Locale

@Composable
fun LeaderboardScreen(
    playerXp: Int,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    var selectedTab by remember { mutableStateOf(0) } // 0 = Global, 1 = Country
    val numberFmt = remember { NumberFormat.getNumberInstance(Locale.US) }

    val displayedPlayers = remember(selectedTab) {
        if (selectedTab == 0) {
            WordQuestData.LEADERBOARD
        } else {
            WordQuestData.LEADERBOARD.filter { it.country == "🇺🇸" || it.rank <= 3 }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .statusBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(1.dp, GlassBorder, CircleShape)
                        .testTag("leaderboard_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = TextPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.label_leaderboard),
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NeonGreen.copy(alpha = 0.2f))
                        .border(1.5.dp, NeonGreen.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = stringResource(R.string.cd_globe),
                        tint = NeonGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Global / Country Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(CircleShape)
                    .background(GlassSurface)
                    .border(1.dp, GlassBorder, CircleShape)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TabPillButton(
                    label = stringResource(R.string.label_global),
                    selected = selectedTab == 0,
                    tag = "leaderboard_global_tab",
                    modifier = Modifier.weight(1f),
                    onClick = { selectedTab = 0 }
                )
                TabPillButton(
                    label = stringResource(R.string.label_country),
                    selected = selectedTab == 1,
                    tag = "leaderboard_country_tab",
                    modifier = Modifier.weight(1f),
                    onClick = { selectedTab = 1 }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Player List
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 128.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(displayedPlayers, key = { it.id }) { player ->
                    LeaderboardRow(player = player, numberFmt = numberFmt)
                }
            }
        }

        // Pinned "YOU" bottom footer
        Surface(
            color = BackgroundDark.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.3f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(NeonGreen.copy(alpha = 0.12f))
                        .border(1.5.dp, NeonGreen.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Slate800)
                            .border(2.dp, NeonGreen, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ME",
                            color = NeonGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                        AsyncImage(
                            model = "https://picsum.photos/seed/me/100/100",
                            contentDescription = "Your avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.label_you_rank),
                            color = TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(0.65f)
                                    .clip(CircleShape)
                                    .background(NeonGreen)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = numberFmt.format(10550 + playerXp),
                            color = NeonGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                        Text(
                            text = stringResource(R.string.label_score),
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabPillButton(
    label: String,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) NeonGreen else Color.Transparent,
        modifier = modifier
            .height(48.dp)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (selected) BackgroundDark else TextSecondary,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun LeaderboardRow(
    player: Player,
    numberFmt: NumberFormat
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = player.rank.toString(),
            color = if (player.rank == 1) YellowGold else TextSecondary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.width(24.dp)
        )

        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Slate800)
                .border(1.5.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = player.name.take(2).uppercase(),
                color = TextSecondary,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp
            )
            AsyncImage(
                model = player.avatar,
                contentDescription = player.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${player.name} ${player.country}",
                color = TextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp
            )
            Text(
                text = stringResource(R.string.label_level_format, player.level),
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = numberFmt.format(player.points),
                color = NeonGreen,
                fontWeight = FontWeight.Black,
                fontSize = 17.sp
            )
            Text(
                text = stringResource(R.string.label_pts),
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp
            )
        }
    }
}
