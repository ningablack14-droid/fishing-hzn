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
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Waves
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.UpgradeType
import com.example.ui.components.BoatPreviewCanvas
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
fun ShopScreen(
    uiState: FishingUiState,
    onPurchaseUpgrade: (UpgradeType) -> Unit,
    onBuyOrEquipBoat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val nextMilestone = ((uiState.save.level / 5) + 1) * 5

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OceanMidnight)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // Header Summary
        Surface(
            color = OceanDeep,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SunlitTurquoise.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "متجر الصيد والترسانة",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SeaFoam
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = CoralGold, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${uiState.save.coins}",
                            style = MaterialTheme.typography.titleLarge,
                            color = CoralGold
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (uiState.save.upgradeAttempts > 0) CoralGold.copy(alpha = 0.2f) else OceanCard,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "محاولات التطوير المتبقية: ${uiState.save.upgradeAttempts}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (uiState.save.upgradeAttempts > 0) CoralGold else MistText,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("upgrade_attempts_badge")
                        )
                    }
                    Text(
                        text = "محاولة إضافية عند المستوى $nextMilestone",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistText
                    )
                }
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
                modifier = Modifier.testTag("shop_upgrades_tab"),
                text = { Text("التطويرات (7)", style = MaterialTheme.typography.titleMedium) }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                modifier = Modifier.testTag("shop_boats_tab"),
                text = { Text("تطوير القارب (${GameCatalog.boats.size})", style = MaterialTheme.typography.titleMedium) }
            )
        }

        Spacer(Modifier.height(10.dp))

        if (selectedSubTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(UpgradeType.entries, key = { it.name }) { type ->
                    val currentLvl = uiState.upgradeLevel(type)
                    val isMax = currentLvl >= type.maxLevel
                    val price = GameCatalog.getUpgradePrice(type, currentLvl)
                    val currentStat = GameCatalog.formatUpgradeStat(type, currentLvl)
                    val nextStat = if (isMax) "الحد الأقصى" else GameCatalog.formatUpgradeStat(type, currentLvl + 1)
                    val canBuy = !isMax && uiState.save.coins >= price && uiState.save.upgradeAttempts > 0

                    Card(
                        colors = CardDefaults.cardColors(containerColor = OceanCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(OceanCardElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = upgradeIcon(type),
                                            contentDescription = type.title,
                                            tint = AquaGlow
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = type.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = SeaFoam
                                        )
                                        Text(
                                            text = "المستوى $currentLvl / ${type.maxLevel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CoralGold
                                        )
                                    }
                                }

                                Button(
                                    onClick = { onPurchaseUpgrade(type) },
                                    enabled = !isMax,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (canBuy) CoralGold else OceanCardElevated,
                                        contentColor = if (canBuy) OceanMidnight else SeaFoam
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("upgrade_btn_${type.name.lowercase()}")
                                ) {
                                    if (isMax) {
                                        Text("مكتمل", style = MaterialTheme.typography.labelLarge)
                                    } else {
                                        Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("$price", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = type.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText
                            )
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { currentLvl.toFloat() / type.maxLevel },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = AquaGlow,
                                trackColor = OceanMidnight
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "الحالي: $currentStat",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaFoam
                                )
                                Text(
                                    text = "التالي: $nextStat",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(GameCatalog.boats, key = { it.id }) { boat ->
                    val isOwned = boat.id in uiState.save.ownedBoatIds
                    val isEquipped = boat.id == uiState.save.equippedBoatId

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isEquipped) OceanCardElevated else OceanCard
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isEquipped) 2.dp else 1.dp,
                                color = if (isEquipped) CoralGold else Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(18.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            BoatPreviewCanvas(
                                boat = boat,
                                boatVisualTier = uiState.boatVisualTier,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = boat.arabicName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SeaFoam
                                    )
                                    Text(
                                        text = boat.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MistText
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "المعدات: ${boat.gearDescription} • مكافأة سعر ${boat.bonusCatchMultiplier}x",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AquaGlow
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Button(
                                    onClick = { onBuyOrEquipBoat(boat.id) },
                                    enabled = !isEquipped,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            isEquipped -> EmeraldSuccess
                                            isOwned -> SunlitTurquoise
                                            else -> CoralGold
                                        },
                                        contentColor = OceanMidnight
                                    ),
                                    modifier = Modifier.testTag("boat_btn_${boat.id}")
                                ) {
                                    if (isEquipped) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("مُجهّز")
                                    } else if (isOwned) {
                                        Text("استخدام")
                                    } else {
                                        Text("شراء ${boat.price}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun upgradeIcon(type: UpgradeType): ImageVector = when (type) {
    UpgradeType.CATCH_PER_CAST -> Icons.Filled.Phishing
    UpgradeType.BUCKET_CAPACITY -> Icons.Filled.Inventory2
    UpgradeType.BOAT_TIER -> Icons.Filled.DirectionsBoat
    UpgradeType.HEAVY_LIFT -> Icons.Filled.FitnessCenter
    UpgradeType.REEL_SPEED -> Icons.Filled.Speed
    UpgradeType.MAX_DEPTH -> Icons.Filled.Waves
    UpgradeType.ROD_STRENGTH -> Icons.Filled.Build
}
