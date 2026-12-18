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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CobaltCard
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GoldSpark
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

private data class MemoryCard(
    val id: Int,
    val pairId: Int,
    val icon: ImageVector,
    val color: Color,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
)

private fun createDeck(): List<MemoryCard> {
    val symbols = listOf(
        Pair(Icons.Rounded.Diamond, SuccessGreen),
        Pair(Icons.Rounded.Star, GoldSpark),
        Pair(Icons.Rounded.Bolt, CobaltCard),
        Pair(Icons.Rounded.Favorite, ErrorCoral),
        Pair(Icons.Rounded.Shield, Color(0xFF8B5CF6)),
        Pair(Icons.Rounded.AutoAwesome, Color(0xFF06B6D4)),
    )
    return symbols.flatMapIndexed { pairIdx, (icon, color) ->
        listOf(
            MemoryCard(id = pairIdx * 2, pairId = pairIdx, icon = icon, color = color),
            MemoryCard(id = pairIdx * 2 + 1, pairId = pairIdx, icon = icon, color = color),
        )
    }.shuffled()
}

@Composable
fun BlockMatchGame(
    bestMoves: Int,
    onFinishGame: (moves: Int, requestedPoints: Int, onAwarded: (Int) -> Unit) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onExit)

    var cards by remember { mutableStateOf(createDeck()) }
    var firstFlippedIndex by remember { mutableStateOf<Int?>(null) }
    var secondFlippedIndex by remember { mutableStateOf<Int?>(null) }
    var isChecking by remember { mutableStateOf(false) }
    var moves by remember { mutableIntStateOf(0) }
    var matchedPairs by remember { mutableIntStateOf(0) }
    var awardedPoints by remember { mutableIntStateOf(0) }
    var isWon by remember { mutableStateOf(false) }

    fun resetGame() {
        cards = createDeck()
        firstFlippedIndex = null
        secondFlippedIndex = null
        isChecking = false
        moves = 0
        matchedPairs = 0
        awardedPoints = 0
        isWon = false
    }

    LaunchedEffect(secondFlippedIndex) {
        val first = firstFlippedIndex ?: return@LaunchedEffect
        val second = secondFlippedIndex ?: return@LaunchedEffect
        isChecking = true
        delay(650L)
        val deck = cards.toMutableList()
        if (deck[first].pairId == deck[second].pairId) {
            deck[first] = deck[first].copy(isMatched = true)
            deck[second] = deck[second].copy(isMatched = true)
            matchedPairs += 1
        } else {
            deck[first] = deck[first].copy(isFaceUp = false)
            deck[second] = deck[second].copy(isFaceUp = false)
        }
        cards = deck
        firstFlippedIndex = null
        secondFlippedIndex = null
        isChecking = false

        if (matchedPairs == 6 && !isWon) {
            isWon = true
            val pts = when {
                moves <= 9 -> 65
                moves <= 13 -> 45
                else -> 30
            }
            onFinishGame(moves, pts) { awarded ->
                awardedPoints = awarded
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onExit,
                modifier = Modifier.testTag("block_match_exit"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Arcade",
                )
            }
            Text(
                text = "Block Match",
                style = MaterialTheme.typography.titleLarge,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = if (bestMoves > 0) "Best $bestMoves" else "Best --",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Stats Strip
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$moves", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Moves", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "$matchedPairs / 6",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text("Pairs Found", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (moves <= 9) "65 pts" else if (moves <= 13) "45 pts" else "30 pts",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = GoldSpark,
                    )
                    Text("Bonus Tier", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (isWon) {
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
                        .background(SuccessGreen.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "All pairs matched",
                        tint = SuccessGreen,
                        modifier = Modifier.size(46.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text("Board Cleared!", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Matched all 6 pairs in $moves moves.",
                    style = MaterialTheme.typography.bodyLarge,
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
                    onClick = ::resetGame,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("block_match_replay_button"),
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
        } else {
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
                            val idx = row * 3 + col
                            val card = cards[idx]
                            MemoryTile(
                                card = card,
                                onClick = {
                                    if (isChecking || card.isFaceUp || card.isMatched) return@MemoryTile
                                    val updated = cards.toMutableList()
                                    updated[idx] = card.copy(isFaceUp = true)
                                    cards = updated
                                    if (firstFlippedIndex == null) {
                                        firstFlippedIndex = idx
                                    } else {
                                        moves += 1
                                        secondFlippedIndex = idx
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .testTag("memory_card_$idx"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryTile(
    card: MemoryCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val revealed = card.isFaceUp || card.isMatched
    val rotation by animateFloatAsState(
        targetValue = if (revealed) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "flip_anim",
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            card.isMatched -> card.color.copy(alpha = 0.22f)
            revealed -> card.color.copy(alpha = 0.14f)
            else -> MaterialTheme.colorScheme.secondaryContainer
        },
        label = "card_bg",
    )
    val borderColor = if (revealed) card.color else MaterialTheme.colorScheme.outlineVariant

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = if (card.isMatched) 2.5.dp else 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(22.dp),
            )
            .clickable(enabled = !revealed, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (rotation > 90f) {
                Icon(
                    imageVector = card.icon,
                    contentDescription = "Matched emblem",
                    tint = card.color,
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer { rotationY = 180f },
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.QuestionMark,
                    contentDescription = "Hidden card",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.size(30.dp),
                )
            }
        }
    }
}
