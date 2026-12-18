package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GoldSpark
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay
import kotlin.random.Random

private enum class TileKind { EMPTY, GEM, STAR, HAZARD }

private enum class GamePhase { READY, PLAYING, FINISHED }

@Composable
fun GemCatchGame(
    bestScore: Int,
    onFinishGame: (rawScore: Int, requestedPoints: Int, onAwarded: (Int) -> Unit) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onExit)

    val gridSize = 12 // 4 rows x 3 columns
    var phase by remember { mutableStateOf(GamePhase.READY) }
    var timeLeft by remember { mutableIntStateOf(25) }
    var lives by remember { mutableIntStateOf(3) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var tiles by remember { mutableStateOf(List(gridSize) { TileKind.EMPTY }) }
    var awardedPoints by remember { mutableIntStateOf(0) }
    var recorded by remember { mutableStateOf(false) }

    fun resetAndStart() {
        timeLeft = 25
        lives = 3
        score = 0
        combo = 0
        awardedPoints = 0
        recorded = false
        tiles = List(gridSize) { TileKind.EMPTY }
        phase = GamePhase.PLAYING
    }

    // Game timer loop
    LaunchedEffect(phase) {
        if (phase != GamePhase.PLAYING) return@LaunchedEffect
        while (timeLeft > 0 && lives > 0) {
            delay(1000L)
            timeLeft -= 1
        }
        if (phase == GamePhase.PLAYING) {
            phase = GamePhase.FINISHED
        }
    }

    // Tile spawner loop
    LaunchedEffect(phase) {
        if (phase != GamePhase.PLAYING) return@LaunchedEffect
        while (phase == GamePhase.PLAYING) {
            val next = MutableList(gridSize) { TileKind.EMPTY }
            val gemCount = Random.nextInt(2, 4)
            val indices = (0 until gridSize).shuffled().take(gemCount + 1)
            indices.forEachIndexed { idx, slot ->
                next[slot] = when {
                    idx == 0 && Random.nextFloat() < 0.35f -> TileKind.STAR
                    idx == indices.lastIndex && Random.nextFloat() < 0.65f -> TileKind.HAZARD
                    else -> TileKind.GEM
                }
            }
            tiles = next
            val speedMs = (950L - ((25 - timeLeft) * 16L)).coerceAtLeast(520L)
            delay(speedMs)
        }
    }

    // Record result once when game finishes
    LaunchedEffect(phase) {
        if (phase == GamePhase.FINISHED && !recorded) {
            recorded = true
            val requested = (score / 4).coerceIn(10, 75)
            onFinishGame(score, requested) { pts ->
                awardedPoints = pts
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 540.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onExit,
                modifier = Modifier.testTag("gem_catch_exit"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Arcade",
                )
            }
            Text(
                text = "Gem Catch Reflex",
                style = MaterialTheme.typography.titleLarge,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = "Best $bestScore",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // HUD Strip
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Time left",
                        tint = if (timeLeft <= 5) ErrorCoral else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${timeLeft}s",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (timeLeft <= 5) ErrorCoral else MaterialTheme.colorScheme.onSurface,
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (combo >= 3) {
                        Text(
                            text = "${combo}x combo!",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldSpark,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(3) { idx ->
                        Icon(
                            imageVector = if (idx < lives) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Heart",
                            tint = ErrorCoral,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        when (phase) {
            GamePhase.READY -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                text = "Ready to Tap?",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = "Score as many points as you can in 25 seconds!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                LegendItem(Icons.Rounded.Diamond, SuccessGreen, "+10 Gem")
                                LegendItem(Icons.Rounded.Star, GoldSpark, "+25 Star")
                                LegendItem(Icons.Rounded.Dangerous, ErrorCoral, "-1 Heart")
                            }
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = ::resetAndStart,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("gem_catch_start_button"),
                            ) {
                                Text("Start Round", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            GamePhase.PLAYING -> {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    for (row in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            for (col in 0 until 3) {
                                val index = row * 3 + col
                                val kind = tiles[index]
                                GemTile(
                                    kind = kind,
                                    onClick = {
                                        if (kind == TileKind.EMPTY) return@GemTile
                                        val updated = tiles.toMutableList()
                                        updated[index] = TileKind.EMPTY
                                        tiles = updated
                                        when (kind) {
                                            TileKind.GEM -> {
                                                combo += 1
                                                val bonus = if (combo >= 5) 5 else 0
                                                score += 10 + bonus
                                            }
                                            TileKind.STAR -> {
                                                combo += 1
                                                score += 25
                                            }
                                            TileKind.HAZARD -> {
                                                combo = 0
                                                lives = (lives - 1).coerceAtLeast(0)
                                                if (lives == 0) phase = GamePhase.FINISHED
                                            }
                                            TileKind.EMPTY -> Unit
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .testTag("gem_tile_$index"),
                                )
                            }
                        }
                    }
                }
            }

            GamePhase.FINISHED -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(GoldSpark.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Round over",
                            tint = GoldSpark,
                            modifier = Modifier.size(46.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Round Complete!",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = "Final score: $score",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(20.dp))
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "VIRTUAL POINTS AWARDED",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "+$awardedPoints",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = ::resetAndStart,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("gem_catch_replay_button"),
                    ) {
                        Text("Play Again", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onExit,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Text("Back to Arcade")
                    }
                }
            }
        }
    }
}

@Composable
private fun GemTile(
    kind: TileKind,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (kind == TileKind.EMPTY) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "tile_scale",
    )
    val bgColor by animateColorAsState(
        targetValue = when (kind) {
            TileKind.EMPTY -> MaterialTheme.colorScheme.surfaceContainerLow
            TileKind.GEM -> SuccessGreen.copy(alpha = 0.18f)
            TileKind.STAR -> GoldSpark.copy(alpha = 0.22f)
            TileKind.HAZARD -> ErrorCoral.copy(alpha = 0.18f)
        },
        label = "tile_bg",
    )
    val borderColor = when (kind) {
        TileKind.EMPTY -> MaterialTheme.colorScheme.outlineVariant
        TileKind.GEM -> SuccessGreen
        TileKind.STAR -> GoldSpark
        TileKind.HAZARD -> ErrorCoral
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = if (kind == TileKind.EMPTY) 1.dp else 2.dp,
                color = borderColor,
                shape = RoundedCornerShape(22.dp),
            )
            .clickable(enabled = kind != TileKind.EMPTY, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (kind) {
                TileKind.GEM -> Icon(
                    imageVector = Icons.Rounded.Diamond,
                    contentDescription = "Emerald Gem",
                    tint = SuccessGreen,
                    modifier = Modifier.size(44.dp),
                )
                TileKind.STAR -> Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Gold Star",
                    tint = GoldSpark,
                    modifier = Modifier.size(48.dp),
                )
                TileKind.HAZARD -> Icon(
                    imageVector = Icons.Rounded.Dangerous,
                    contentDescription = "Hazard Block",
                    tint = ErrorCoral,
                    modifier = Modifier.size(44.dp),
                )
                TileKind.EMPTY -> Unit
            }
        }
    }
}

@Composable
private fun LegendItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
