package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ContentCatalog
import com.example.data.RewardItem
import com.example.data.RewardType
import com.example.ui.MainUiState
import com.example.ui.components.PointsPill
import com.example.ui.components.TransactionRow
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GoldSpark
import com.example.ui.theme.SuccessGreen

private enum class VaultFilter(val label: String) {
    ALL("All"),
    UNLOCKED("Unlocked"),
    LOCKED("Locked"),
}

@Composable
fun VaultScreen(
    state: MainUiState,
    onRedeemOrEquip: (RewardItem) -> Unit,
    onEquipDefaultEmerald: () -> Unit,
    onResetProgress: () -> Unit,
    onOpenSafeInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf(VaultFilter.ALL) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val filteredRewards = remember(filter, state.unlockedRewardIds) {
        ContentCatalog.rewards.filter { item ->
            val unlocked = state.unlockedRewardIds.contains(item.id)
            when (filter) {
                VaultFilter.ALL -> true
                VaultFilter.UNLOCKED -> unlocked
                VaultFilter.LOCKED -> !unlocked
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Virtual Vault",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "In-app cosmetic unlocks & point history",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                PointsPill(points = state.profile.pointsBalance)
                IconButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.testTag("vault_reset_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = "Reset local progress",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Transparent safety banner
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                onClick = onOpenSafeInfo,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "Safe local demo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Virtual cosmetic items only — no real Robux are generated. Saved locally on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }

        // Default theme switcher chip if user unlocked another accent
        if (state.unlockedRewardIds.any { it.startsWith("accent_") }) {
            item {
                val isEmeraldActive = state.profile.equippedAccent == AccentTheme.EMERALD.id
                OutlinedButton(
                    onClick = onEquipDefaultEmerald,
                    enabled = !isEmeraldActive,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isEmeraldActive) "Emerald Mint Active" else "Switch Back to Emerald Mint",
                    )
                }
            }
        }

        // Filter Chips
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VaultFilter.entries.forEach { entry ->
                    FilterChip(
                        selected = filter == entry,
                        onClick = { filter = entry },
                        label = { Text(entry.label) },
                        modifier = Modifier.testTag("vault_filter_${entry.name.lowercase()}"),
                    )
                }
            }
        }

        if (filteredRewards.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = if (filter == VaultFilter.UNLOCKED) "No rewards unlocked yet" else "All rewards unlocked!",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (filter == VaultFilter.UNLOCKED) {
                                "Play daily quizzes and mini-games to earn virtual points."
                            } else {
                                "Awesome work collecting every cosmetic item in the Vault!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(filteredRewards, key = { it.id }) { item ->
                val unlocked = state.unlockedRewardIds.contains(item.id)
                val equipped = when (item.type) {
                    RewardType.THEME_ACCENT -> state.profile.equippedAccent == item.payload
                    RewardType.TITLE -> state.profile.equippedTitle == item.payload
                    else -> unlocked
                }
                val canAfford = state.profile.pointsBalance >= item.cost

                RewardCatalogCard(
                    item = item,
                    unlocked = unlocked,
                    equipped = equipped,
                    canAfford = canAfford,
                    onClick = { onRedeemOrEquip(item) },
                )
            }
        }

        // Full Point Ledger History
        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Point History",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        if (state.transactions.isEmpty()) {
            item {
                Text(
                    text = "Your earned and redeemed virtual points will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    Column {
                        state.transactions.forEachIndexed { idx, tx ->
                            TransactionRow(tx = tx)
                            if (idx < state.transactions.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Local Progress?") },
            text = {
                Text("This clears your virtual points balance, streak, high scores, and unlocked rewards stored on this device.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorCoral),
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun RewardCatalogCard(
    item: RewardItem,
    unlocked: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
) {
    val (icon: ImageVector, tint: Color) = when (item.type) {
        RewardType.THEME_ACCENT -> Icons.Rounded.Palette to MaterialTheme.colorScheme.secondary
        RewardType.BADGE -> Icons.Rounded.WorkspacePremium to GoldSpark
        RewardType.TITLE -> Icons.Rounded.AutoAwesome to MaterialTheme.colorScheme.primary
        RewardType.FRAME -> Icons.Rounded.Diamond to SuccessGreen
        RewardType.TROPHY -> Icons.Rounded.EmojiEvents to GoldSpark
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (equipped) 1.8.dp else 1.dp,
                color = if (equipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(22.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = item.title,
                    tint = tint,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (unlocked) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Unlocked",
                            tint = SuccessGreen,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = onClick,
                enabled = !equipped && (unlocked || canAfford),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("reward_button_${item.id}"),
            ) {
                if (unlocked) {
                    Text(
                        text = if (equipped) "Active" else "Equip",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Diamond,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "${item.cost}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
