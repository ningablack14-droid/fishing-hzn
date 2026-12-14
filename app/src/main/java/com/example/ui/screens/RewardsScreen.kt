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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.AchievementDef
import com.example.ui.components.FishPreviewCanvas
import com.example.ui.theme.AquaGlow
import com.example.ui.theme.CoralGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanCardElevated
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanMidnight
import com.example.ui.theme.SeaFoam
import com.example.ui.theme.SunlitTurquoise
import com.example.viewmodel.FishingUiState

@Composable
fun RewardsScreen(
    uiState: FishingUiState,
    onClaimDailyReward: () -> Unit,
    onClaimAchievement: (AchievementDef) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OceanMidnight)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Surface(
            color = OceanDeep,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CoralGold.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "المكافآت والإنجازات",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SeaFoam
                    )
                    Text(
                        text = "المكتشف: ${uiState.save.discoveredSpeciesIds.size}/${GameCatalog.fishSpecies.size} نوع سمك",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistText
                    )
                }
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CoralGold, modifier = Modifier.size(32.dp))
            }
        }

        Spacer(Modifier.height(10.dp))

        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = OceanDeep,
            contentColor = AquaGlow,
            modifier = Modifier.clip(RoundedCornerShape(14.dp))
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("اليومية والإنجازات", style = MaterialTheme.typography.titleMedium) }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("موسوعة الأسماك (${GameCatalog.fishSpecies.size})", style = MaterialTheme.typography.titleMedium) }
            )
        }

        Spacer(Modifier.height(10.dp))

        if (selectedSubTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                // Daily Rewards Section
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = OceanCardElevated),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, CoralGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = CoralGold)
                                    Spacer(Modifier.width(8.dp))
                                    Text("المكافأة اليومية", style = MaterialTheme.typography.titleLarge, color = SeaFoam)
                                }
                                Button(
                                    onClick = onClaimDailyReward,
                                    enabled = uiState.canClaimDailyReward,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CoralGold,
                                        contentColor = OceanMidnight
                                    ),
                                    modifier = Modifier.testTag("claim_daily_reward_button")
                                ) {
                                    Text(if (uiState.canClaimDailyReward) "استلام اليوم" else "تم الاستلام")
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GameCatalog.dailyRewards.forEach { day ->
                                    val isCurrent = day.dayIndex == (uiState.save.dailyStreakIndex % GameCatalog.dailyRewards.size)
                                    Surface(
                                        color = if (isCurrent) CoralGold.copy(alpha = 0.25f) else OceanMidnight.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(
                                                width = if (isCurrent) 1.5.dp else 0.dp,
                                                color = if (isCurrent) CoralGold else Color.Transparent,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("${day.dayIndex + 1}", style = MaterialTheme.typography.labelSmall, color = MistText)
                                            Text("${day.coins}", style = MaterialTheme.typography.labelLarge, color = CoralGold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Achievements List
                items(GameCatalog.achievements, key = { it.id }) { ach ->
                    val progress = uiState.achievementProgress(ach).coerceAtMost(ach.targetValue)
                    val isClaimed = ach.id in uiState.save.claimedAchievementIds
                    val isComplete = progress >= ach.targetValue

                    Card(
                        colors = CardDefaults.cardColors(containerColor = OceanCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ach.title, style = MaterialTheme.typography.titleMedium, color = SeaFoam)
                                    Text(ach.description, style = MaterialTheme.typography.bodyMedium, color = MistText)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "المكافأة: ${ach.coinReward} عملة + ${ach.xpReward} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CoralGold
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                if (isClaimed) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "مكتمل", tint = EmeraldSuccess, modifier = Modifier.size(28.dp))
                                } else {
                                    Button(
                                        onClick = { onClaimAchievement(ach) },
                                        enabled = isComplete,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isComplete) EmeraldSuccess else OceanCardElevated,
                                            contentColor = OceanMidnight
                                        ),
                                        modifier = Modifier.testTag("claim_ach_${ach.id}")
                                    ) {
                                        Text(if (isComplete) "استلام" else "$progress/${ach.targetValue}", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress.toFloat() / ach.targetValue.coerceAtLeast(1) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (isClaimed || isComplete) EmeraldSuccess else AquaGlow,
                                trackColor = OceanMidnight
                            )
                        }
                    }
                }
            }
        } else {
            // 36 Fish Species Encyclopedia
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(GameCatalog.fishSpecies, key = { it.id }) { sp ->
                    val discovered = sp.id in uiState.save.discoveredSpeciesIds
                    val depthZone = GameCatalog.depths.getOrNull(sp.depthIndex)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = OceanCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (discovered) {
                                FishPreviewCanvas(species = sp, modifier = Modifier.size(58.dp))
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(OceanMidnight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.HelpOutline, contentDescription = null, tint = MistText)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (discovered) sp.arabicName else "سمكة غير مكتشفة",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SeaFoam
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = sp.rarity.arabicName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sp.rarity.color
                                    )
                                }
                                Text(
                                    text = "العمق ${sp.depthIndex + 1}: ${depthZone?.arabicName.orEmpty()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AquaGlow
                                )
                                Text(
                                    text = if (discovered) {
                                        "${sp.description} • ~${sp.baseWeightKg} كجم • ${sp.baseLengthCm} سم"
                                    } else {
                                        "اصطدها من عمق ${depthZone?.arabicName.orEmpty()} لاكتشاف تفاصيلها"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistText
                                )
                            }
                            if (discovered) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = CoralGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("${sp.basePrice}", style = MaterialTheme.typography.labelLarge, color = CoralGold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
