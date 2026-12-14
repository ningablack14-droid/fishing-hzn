package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MainDestination
import com.example.ui.screens.FishingScreen
import com.example.ui.screens.KitchenScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.AquaGlow
import com.example.ui.theme.CoralGold
import com.example.ui.theme.FishingMasterTheme
import com.example.ui.theme.MistText
import com.example.ui.theme.OceanCardElevated
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanMidnight
import com.example.ui.theme.SeaFoam
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private var gameViewModelRef: GameViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FishingMasterTheme {
                val viewModel: GameViewModel = viewModel()
                gameViewModelRef = viewModel
                FishingMasterApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        gameViewModelRef?.let { vm ->
            if (!vm.uiState.value.save.isMuted) {
                vm.soundEngine.startAmbientOcean()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        gameViewModelRef?.soundEngine?.stopAmbientOcean()
    }
}

@Composable
fun FishingMasterApp(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.currentTab != MainDestination.FISHING) {
        BackHandler {
            viewModel.selectTab(MainDestination.FISHING)
        }
    }

    // Auto-dismiss banner after 3.2 seconds
    LaunchedEffect(uiState.bannerMessage) {
        if (uiState.bannerMessage != null) {
            delay(3200L)
            viewModel.dismissBanner()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = OceanMidnight,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(
                containerColor = OceanDeep,
                contentColor = SeaFoam
            ) {
                val badgeCounts = mapOf(
                    MainDestination.FISHING to 0,
                    MainDestination.KITCHEN to uiState.save.bucketFish.size,
                    MainDestination.SHOP to uiState.save.upgradeAttempts,
                    MainDestination.REWARDS to (if (uiState.canClaimDailyReward) 1 else 0) + uiState.claimableAchievementsCount
                )

                MainDestination.entries.forEach { dest ->
                    val selected = uiState.currentTab == dest
                    val count = badgeCounts[dest] ?: 0
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(dest) },
                        modifier = Modifier.testTag("nav_${dest.name.lowercase()}"),
                        icon = {
                            val icon = when (dest) {
                                MainDestination.FISHING -> Icons.Filled.Phishing
                                MainDestination.KITCHEN -> Icons.Filled.Restaurant
                                MainDestination.SHOP -> Icons.Filled.ShoppingBag
                                MainDestination.REWARDS -> Icons.Filled.EmojiEvents
                            }
                            if (count > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = CoralGold,
                                            contentColor = OceanMidnight
                                        ) {
                                            Text("$count")
                                        }
                                    }
                                ) {
                                    Icon(icon, contentDescription = dest.title)
                                }
                            } else {
                                Icon(icon, contentDescription = dest.title)
                            }
                        },
                        label = { Text(dest.title, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OceanMidnight,
                            selectedTextColor = AquaGlow,
                            indicatorColor = AquaGlow,
                            unselectedIconColor = MistText,
                            unselectedTextColor = MistText
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.currentTab) {
                MainDestination.FISHING -> FishingScreen(
                    uiState = uiState,
                    onCastLine = viewModel::castLine,
                    onReelUp = viewModel::startReelUp,
                    onUnderwaterTap = viewModel::onUnderwaterTap,
                    onUnderwaterDrag = viewModel::onUnderwaterDrag,
                    onSelectDepth = viewModel::selectDepth,
                    onToggleMute = viewModel::toggleMute,
                    onNavigateTab = viewModel::selectTab,
                    onSellFish = viewModel::sellSingleFish,
                    onSellAllFish = viewModel::sellAllFish,
                    onSendFishToKitchen = viewModel::selectFishForKitchen
                )
                MainDestination.KITCHEN -> KitchenScreen(
                    uiState = uiState,
                    onSelectFish = viewModel::selectFishForKitchen,
                    onPerformKitchenStep = viewModel::performKitchenStep,
                    onSellFish = viewModel::sellSingleFish,
                    onNavigateToFishing = { viewModel.selectTab(MainDestination.FISHING) }
                )
                MainDestination.SHOP -> ShopScreen(
                    uiState = uiState,
                    onPurchaseUpgrade = viewModel::purchaseUpgrade,
                    onBuyOrEquipBoat = viewModel::buyOrEquipBoat
                )
                MainDestination.REWARDS -> RewardsScreen(
                    uiState = uiState,
                    onClaimDailyReward = viewModel::claimDailyReward,
                    onClaimAchievement = viewModel::claimAchievement
                )
            }

            // Floating Toast Banner
            AnimatedVisibility(
                visible = uiState.bannerMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 64.dp, start = 16.dp, end = 16.dp)
            ) {
                uiState.bannerMessage?.let { msg ->
                    Surface(
                        color = OceanCardElevated.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(16.dp),
                        tonalElevation = 8.dp,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CoralGold)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SeaFoam
                            )
                        }
                    }
                }
            }
        }
    }
}
