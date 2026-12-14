package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.model.FishingPhase
import com.example.model.MainDestination
import com.example.ui.components.FishPreviewCanvas
import com.example.ui.components.drawSeaSurfaceAndFishingScene
import com.example.ui.theme.AquaGlow
import com.example.ui.theme.CoralDanger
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
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FishingScreen(
    uiState: FishingUiState,
    onCastLine: () -> Unit,
    onReelUp: () -> Unit,
    onUnderwaterTap: (Float, Float) -> Unit,
    onUnderwaterDrag: (Float, Float) -> Unit,
    onSelectDepth: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onNavigateTab: (MainDestination) -> Unit,
    onSellFish: (String) -> Unit,
    onSellAllFish: () -> Unit,
    onSendFishToKitchen: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDepthSheet by remember { mutableStateOf(false) }
    var showBucketSheet by remember { mutableStateOf(false) }

    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(uiState.screenShakeTrigger) {
        if (uiState.screenShakeTrigger > 0) {
            repeat(4) {
                shakeAnim.animateTo(12f, tween(35))
                shakeAnim.animateTo(-12f, tween(35))
            }
            shakeAnim.animateTo(0f, tween(40))
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sea_waves")
    val waveTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 62.8318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val currentBoat = remember(uiState.save.equippedBoatId) {
        GameCatalog.boatById(uiState.save.equippedBoatId)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(shakeAnim.value.roundToInt(), 0) }
    ) {
        // Full interactive animated Ocean & Boat Canvas
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
            val waterTopPx = heightPx * 0.23f
            val waterHPx = (heightPx - waterTopPx).coerceAtLeast(1f)

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("fishing_ocean_canvas")
                    .pointerInput(uiState.fishingPhase) {
                        detectTapGestures { offset ->
                            val xNorm = (offset.x / widthPx).coerceIn(0f, 1f)
                            val yNorm = ((offset.y - waterTopPx) / waterHPx).coerceIn(0f, 1f)
                            onUnderwaterTap(xNorm, yNorm)
                        }
                    }
                    .pointerInput(uiState.fishingPhase) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val dxNorm = dragAmount.x / widthPx
                            val dyNorm = dragAmount.y / waterHPx
                            onUnderwaterDrag(dxNorm, dyNorm)
                        }
                    }
            ) {
                drawSeaSurfaceAndFishingScene(
                    depth = uiState.currentDepth,
                    boat = currentBoat,
                    boatVisualTier = uiState.boatVisualTier,
                    fishingPhase = uiState.fishingPhase,
                    hookXNorm = uiState.hookXNorm,
                    hookYNorm = uiState.hookYNorm,
                    activeFish = uiState.activeFish,
                    rocks = uiState.rocks,
                    particles = uiState.particles,
                    waveTime = waveTime
                )
            }

            // Floating popups over underwater area
            uiState.popups.forEach { popup ->
                val alpha = (1f - (popup.ageSec / 1.35f)).coerceIn(0f, 1f)
                val xDp = (popup.xNorm * maxWidth.value).coerceIn(28f, maxWidth.value - 150f).dp
                val yDp = (maxHeight.value * 0.23f + popup.yNorm * maxHeight.value * 0.72f).dp
                Surface(
                    color = OceanMidnight.copy(alpha = 0.85f * alpha),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.offset(x = xDp - 50.dp, y = yDp)
                ) {
                    Text(
                        text = popup.text,
                        color = Color(popup.colorHex).copy(alpha = alpha),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Top HUD Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Money & Level Card
                Surface(
                    color = OceanMidnight.copy(alpha = 0.80f),
                    shape = RoundedCornerShape(18.dp),
                    tonalElevation = 4.dp,
                    modifier = Modifier.border(1.dp, SunlitTurquoise.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.MonetizationOn,
                                contentDescription = "رصيد الأموال",
                                tint = CoralGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${uiState.save.coins}",
                                style = MaterialTheme.typography.titleMedium,
                                color = CoralGold,
                                modifier = Modifier.testTag("hud_coins_text")
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(18.dp)
                                .background(MistText.copy(alpha = 0.3f))
                        )

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Star,
                                    contentDescription = "مستوى اللاعب",
                                    tint = AquaGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "المستوى ${uiState.save.level}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SeaFoam
                                )
                            }
                            LinearProgressIndicator(
                                progress = {
                                    (uiState.save.currentXp.toFloat() / uiState.xpNeededForNextLevel.coerceAtLeast(1)).coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .width(92.dp)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = AquaGlow,
                                trackColor = OceanCard
                            )
                        }
                    }
                }

                // Depth Selector Pill & Sound Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = OceanMidnight.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .testTag("depth_selector_button")
                            .border(1.dp, AquaGlow.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .clickable { showDepthSheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Explore,
                                contentDescription = "اختيار العمق",
                                tint = AquaGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Column {
                                Text(
                                    text = uiState.currentDepth.arabicName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SeaFoam,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${uiState.currentDepth.minMeters}-${uiState.currentDepth.maxMeters}م",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistText
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(OceanMidnight.copy(alpha = 0.78f))
                            .testTag("mute_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.save.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "تبديل الصوت",
                            tint = if (uiState.save.isMuted) MistText else AquaGlow
                        )
                    }
                }
            }

            // Secondary Status Strip (Upgrade attempts, Hooked count, Rock warning)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = OceanMidnight.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.clickable { onNavigateTab(MainDestination.SHOP) }
                ) {
                    Text(
                        text = "محاولات التطوير: ${uiState.save.upgradeAttempts}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (uiState.save.upgradeAttempts > 0) CoralGold else MistText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (uiState.fishingPhase != FishingPhase.IDLE) {
                    Surface(
                        color = OceanMidnight.copy(alpha = 0.80f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (uiState.hookedFish.isEmpty()) {
                                "اضغط على السمكة لصيدها • السعة ${uiState.maxCatchPerCast}"
                            } else {
                                "معلّق: ${uiState.hookedFish.size}/${uiState.maxCatchPerCast} • اسحب للأعلى!"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = AquaGlow,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else if (uiState.currentDepth.rockCount > 0) {
                    Surface(
                        color = CoralDanger.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "احذر الصخور! اسحب يميناً ويساراً لتفاديها",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFB4B4),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Bottom Floating Controls (Bucket, Cast / Reel Up, Quick Shop & Kitchen)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Bucket Display Button
                Surface(
                    color = OceanMidnight.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .testTag("bucket_button")
                        .border(
                            1.5.dp,
                            if (uiState.save.bucketFish.size >= uiState.bucketCapacity) CoralDanger else EmeraldSuccess,
                            RoundedCornerShape(18.dp)
                        )
                        .clickable { showBucketSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Inventory2,
                            contentDescription = "عرض الدلو",
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "الدلو",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistText
                            )
                            Text(
                                text = "${uiState.save.bucketFish.size} / ${uiState.bucketCapacity}",
                                style = MaterialTheme.typography.titleMedium,
                                color = SeaFoam
                            )
                        }
                    }
                }

                // Primary Action: Cast Line OR Reel Up
                if (uiState.fishingPhase == FishingPhase.IDLE) {
                    Button(
                        onClick = onCastLine,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralGold,
                            contentColor = OceanMidnight
                        ),
                        shape = RoundedCornerShape(22.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("cast_line_button")
                    ) {
                        Icon(Icons.Filled.Anchor, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("رمي الصنارة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onReelUp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.hookedFish.isNotEmpty()) EmeraldSuccess else SunlitTurquoise,
                            contentColor = OceanMidnight
                        ),
                        shape = RoundedCornerShape(22.dp),
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("reel_line_button")
                    ) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (uiState.hookedFish.isNotEmpty()) {
                                "سحب الصنارة (${uiState.hookedFish.size})"
                            } else {
                                "رفع الصنارة"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Depths Selector Bottom Sheet (All 14 Depths!)
    if (showDepthSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDepthSheet = false },
            containerColor = OceanDeep,
            contentColor = SeaFoam
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "الأعماق البحرية (${GameCatalog.depths.size} عمقاً)",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SeaFoam
                )
                Text(
                    text = "المفتوح حالياً: ${uiState.unlockedDepthsCount} من ${GameCatalog.depths.size} • طوّر أقصى عمق من المتجر",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistText
                )
                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(GameCatalog.depths, key = { it.index }) { zone ->
                        val isUnlocked = zone.requiredDepthUpgradeLevel <= uiState.unlockedDepthsCount
                        val isSelected = zone.index == uiState.save.selectedDepthIndex
                        val zoneSpecies = GameCatalog.speciesForDepth(zone.index)

                        Card(
                            onClick = {
                                onSelectDepth(zone.index)
                                if (isUnlocked) showDepthSheet = false
                            },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) OceanCardElevated else OceanCard
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) AquaGlow else Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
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
                                            .clip(CircleShape)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color(zone.topWaterColorHex), Color(zone.bottomWaterColorHex))
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isUnlocked) Icons.Filled.Waves else Icons.Filled.Lock,
                                            contentDescription = null,
                                            tint = if (isUnlocked) SeaFoam else MistText
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${zone.index + 1}. ${zone.arabicName}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = SeaFoam
                                            )
                                            if (zone.rockCount > 0) {
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = "صخور ×${zone.rockCount}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CoralDanger
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${zone.minMeters}-${zone.maxMeters}م • معامل السعر ${zone.priceMultiplier}x",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CoralGold
                                        )
                                        Text(
                                            text = zoneSpecies.joinToString("، ") { it.arabicName },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MistText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(Modifier.width(8.dp))
                                if (!isUnlocked) {
                                    Text(
                                        text = "عمق ${zone.requiredDepthUpgradeLevel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CoralDanger
                                    )
                                } else if (isSelected) {
                                    Text(
                                        text = "نشط",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AquaGlow
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Bucket Quick Drawer Bottom Sheet
    if (showBucketSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBucketSheet = false },
            containerColor = OceanDeep,
            contentColor = SeaFoam
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "دلو القارب (${uiState.save.bucketFish.size}/${uiState.bucketCapacity})",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SeaFoam
                        )
                        Text(
                            text = "جهّز الأسماك في المطبخ لمضاعفة سعرها حتى 200%!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistText
                        )
                    }
                    if (uiState.save.bucketFish.isNotEmpty()) {
                        Button(
                            onClick = {
                                onSellAllFish()
                                showBucketSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CoralGold,
                                contentColor = OceanMidnight
                            ),
                            modifier = Modifier.testTag("sell_all_bucket_button")
                        ) {
                            Icon(Icons.Filled.Sell, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("بيع الكل")
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                if (uiState.save.bucketFish.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "الدلو فارغ حالياً. ارمِ الصنارة واصطد بعض الأسماك!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MistText
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(uiState.save.bucketFish, key = { it.instanceId }) { fish ->
                            val species = GameCatalog.speciesById(fish.speciesId)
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
                                    FishPreviewCanvas(
                                        species = species,
                                        headRemoved = fish.completedKitchenSteps >= 1,
                                        finsRemoved = fish.completedKitchenSteps >= 2,
                                        isSparklingClean = fish.completedKitchenSteps >= 3,
                                        isSliced = fish.completedKitchenSteps == 4,
                                        isPlated = fish.isFullyPrepared,
                                        modifier = Modifier.size(56.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = species.arabicName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = SeaFoam
                                        )
                                        Text(
                                            text = "${fish.weightKg} كجم • ${fish.lengthCm} سم • ${species.rarity.arabicName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = species.rarity.color
                                        )
                                        Text(
                                            text = "السعر الحالي: ${fish.currentValue} عملة" +
                                                if (fish.isFullyPrepared) " (مجهزة!)" else "",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CoralGold
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilledTonalButton(
                                            onClick = {
                                                onSendFishToKitchen(fish.instanceId)
                                                showBucketSheet = false
                                                onNavigateTab(MainDestination.KITCHEN)
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Filled.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("المطبخ", style = MaterialTheme.typography.labelSmall)
                                        }
                                        Button(
                                            onClick = { onSellFish(fish.instanceId) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EmeraldSuccess,
                                                contentColor = OceanMidnight
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("بيع ${fish.currentValue}", style = MaterialTheme.typography.labelSmall)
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
}
