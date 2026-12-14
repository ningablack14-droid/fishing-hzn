package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.KitchenStep
import com.example.model.MainDestination
import com.example.ui.components.FishPreviewCanvas
import com.example.ui.components.drawProceduralFish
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
import kotlin.math.abs

@Composable
fun KitchenScreen(
    uiState: FishingUiState,
    onSelectFish: (String) -> Unit,
    onPerformKitchenStep: (String) -> Unit,
    onSellFish: (String) -> Unit,
    onNavigateToFishing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bucket = uiState.save.bucketFish
    val selectedFish = bucket.firstOrNull { it.instanceId == uiState.selectedKitchenFishId } ?: bucket.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OceanMidnight)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Kitchen Header
        Surface(
            color = OceanDeep,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, EmeraldSuccess.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Restaurant, contentDescription = null, tint = CoralGold, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "مطبخ ملك الصيد",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SeaFoam
                        )
                        Text(
                            text = "نظّف وقطّع الأسماك باللمس لمضاعفة سعرها قبل البيع!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistText
                        )
                    }
                }
            }
        }

        if (selectedFish == null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = OceanCard),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.Restaurant, contentDescription = null, tint = AquaGlow, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "المطبخ جاهز، لكن الدلو فارغ!",
                        style = MaterialTheme.typography.titleLarge,
                        color = SeaFoam
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "اذهب إلى البحر واصطد بعض الأسماك ثم عد لتجهيزها وبيعها بأعلى سعر.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistText
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onNavigateToFishing,
                        colors = ButtonDefaults.buttonColors(containerColor = CoralGold, contentColor = OceanMidnight)
                    ) {
                        Text("العودة للصيد", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            return
        }

        // Fish Selector Strip from Bucket
        Text(
            text = "اختر سمكة من الدلو (${bucket.size})",
            style = MaterialTheme.typography.titleMedium,
            color = SeaFoam
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(bucket, key = { it.instanceId }) { item ->
                val sp = GameCatalog.speciesById(item.speciesId)
                val isSelected = item.instanceId == selectedFish.instanceId
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) OceanCardElevated else OceanCard
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .width(126.dp)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) CoralGold else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectFish(item.instanceId) }
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FishPreviewCanvas(
                            species = sp,
                            headRemoved = item.completedKitchenSteps >= 1,
                            finsRemoved = item.completedKitchenSteps >= 2,
                            isSparklingClean = item.completedKitchenSteps >= 3,
                            isSliced = item.completedKitchenSteps == 4,
                            isPlated = item.isFullyPrepared,
                            modifier = Modifier.size(50.dp)
                        )
                        Text(
                            text = sp.arabicName,
                            style = MaterialTheme.typography.labelLarge,
                            color = SeaFoam,
                            maxLines = 1
                        )
                        Text(
                            text = "${item.completedKitchenSteps}/5 • ${item.currentValue} عملة",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.isFullyPrepared) EmeraldSuccess else CoralGold
                        )
                    }
                }
            }
        }

        val species = GameCatalog.speciesById(selectedFish.speciesId)
        val currentStep = KitchenStep.entries.getOrNull(selectedFish.completedKitchenSteps)

        // Price Before vs After Card
        Surface(
            color = OceanCard,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("السعر قبل التجهيز", style = MaterialTheme.typography.labelSmall, color = MistText)
                    Text(
                        text = "${selectedFish.baseValue} عملة",
                        style = MaterialTheme.typography.titleMedium,
                        color = SeaFoam
                    )
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(34.dp)
                        .background(MistText.copy(alpha = 0.25f))
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("السعر بعد التجهيز الحالي", style = MaterialTheme.typography.labelSmall, color = MistText)
                    Text(
                        text = "${selectedFish.currentValue} عملة",
                        style = MaterialTheme.typography.titleLarge,
                        color = CoralGold,
                        modifier = Modifier.testTag("kitchen_current_price")
                    )
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(34.dp)
                        .background(MistText.copy(alpha = 0.25f))
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("أقصى سعر ممكن", style = MaterialTheme.typography.labelSmall, color = MistText)
                    Text(
                        text = "${selectedFish.maxPreparedValue} عملة",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldSuccess
                    )
                }
            }
        }

        // Interactive Clean Wooden Prep Cutting Board
        var swipeAccum by remember(selectedFish.instanceId, selectedFish.completedKitchenSteps) {
            mutableFloatStateOf(0f)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFDEB887), Color(0xFFC89D66))
                    )
                )
                .border(3.dp, Color(0xFF8D5524), RoundedCornerShape(22.dp))
                .testTag("kitchen_prep_board")
                .pointerInput(selectedFish.instanceId, selectedFish.completedKitchenSteps) {
                    detectTapGestures {
                        if (!selectedFish.isFullyPrepared) {
                            onPerformKitchenStep(selectedFish.instanceId)
                        }
                    }
                }
                .pointerInput(selectedFish.instanceId, selectedFish.completedKitchenSteps) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        swipeAccum += abs(dragAmount.x) + abs(dragAmount.y)
                        if (swipeAccum > 65f && !selectedFish.isFullyPrepared) {
                            swipeAccum = 0f
                            onPerformKitchenStep(selectedFish.instanceId)
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Clean cutting board wood grain lines
                for (i in 1..4) {
                    val y = size.height * (i / 5f)
                    drawLine(
                        color = Color(0x228D5524),
                        start = Offset(24f, y),
                        end = Offset(size.width - 24f, y),
                        strokeWidth = 2f
                    )
                }

                // Draw the fish in its current clean prep state
                drawProceduralFish(
                    species = species,
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    sizePx = size.minDimension * 0.62f,
                    facingRight = true,
                    wagPhase = 0.2f,
                    headRemoved = selectedFish.completedKitchenSteps >= 1,
                    finsRemoved = selectedFish.completedKitchenSteps >= 2,
                    isSparklingClean = selectedFish.completedKitchenSteps >= 3,
                    isSliced = selectedFish.completedKitchenSteps == 4,
                    isPlated = selectedFish.isFullyPrepared
                )

                // Interactive guide lines for current step (completely clean, no blood!)
                val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                when (currentStep) {
                    KitchenStep.REMOVE_HEAD -> {
                        val cutX = size.width * 0.60f
                        drawLine(
                            color = Color(0xFF0A3D62),
                            start = Offset(cutX, size.height * 0.22f),
                            end = Offset(cutX, size.height * 0.78f),
                            strokeWidth = 4f,
                            pathEffect = dash
                        )
                    }
                    KitchenStep.REMOVE_FINS -> {
                        drawCircle(
                            color = Color(0xFF0A3D62),
                            radius = 28f,
                            center = Offset(size.width * 0.48f, size.height * 0.26f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5f, pathEffect = dash)
                        )
                        drawCircle(
                            color = Color(0xFF0A3D62),
                            radius = 28f,
                            center = Offset(size.width * 0.28f, size.height * 0.50f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5f, pathEffect = dash)
                        )
                    }
                    KitchenStep.CLEAN_FISH -> {
                        drawRoundRect(
                            color = Color(0xFF0096C7),
                            topLeft = Offset(size.width * 0.28f, size.height * 0.30f),
                            size = Size(size.width * 0.44f, size.height * 0.40f),
                            cornerRadius = CornerRadius(24f, 24f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5f, pathEffect = dash)
                        )
                    }
                    KitchenStep.SLICE_FISH -> {
                        for (s in -1..1) {
                            val sx = size.width * 0.50f + s * 46f
                            drawLine(
                                color = Color(0xFF0A3D62),
                                start = Offset(sx, size.height * 0.25f),
                                end = Offset(sx, size.height * 0.75f),
                                strokeWidth = 4f,
                                pathEffect = dash
                            )
                        }
                    }
                    KitchenStep.PLATE_FOR_SALE -> {
                        drawCircle(
                            color = Color(0xFF2EC4B6),
                            radius = size.minDimension * 0.38f,
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f, pathEffect = dash)
                        )
                    }
                    null -> Unit
                }
            }

            // Hint overlay at bottom of board
            Surface(
                color = OceanMidnight.copy(alpha = 0.80f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                Text(
                    text = currentStep?.actionHint ?: "السمكة مجهزة بالكامل وبأعلى قيمة!",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (currentStep == null) EmeraldSuccess else CoralGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // 5 Preparation Steps Progress List
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            KitchenStep.entries.forEach { step ->
                val done = selectedFish.completedKitchenSteps > step.orderIndex
                val active = selectedFish.completedKitchenSteps == step.orderIndex
                Surface(
                    color = when {
                        done -> EmeraldSuccess.copy(alpha = 0.16f)
                        active -> OceanCardElevated
                        else -> OceanCard.copy(alpha = 0.6f)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (active) 1.5.dp else 0.dp,
                            color = if (active) CoralGold else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.ContentCut,
                                contentDescription = null,
                                tint = if (done) EmeraldSuccess else if (active) CoralGold else MistText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${step.orderIndex + 1}. ${step.title}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (done) EmeraldSuccess else SeaFoam
                            )
                        }
                        Text(
                            text = "+${step.valueBoostPercent}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (done) EmeraldSuccess else CoralGold
                        )
                    }
                }
            }
        }

        // Primary Kitchen Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (currentStep != null) {
                Button(
                    onClick = { onPerformKitchenStep(selectedFish.instanceId) },
                    colors = ButtonDefaults.buttonColors(containerColor = SunlitTurquoise, contentColor = OceanMidnight),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kitchen_step_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(currentStep.title, fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = { onSellFish(selectedFish.instanceId) },
                colors = ButtonDefaults.buttonColors(containerColor = CoralGold, contentColor = OceanMidnight),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("kitchen_sell_button")
            ) {
                Icon(Icons.Filled.Sell, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("بيع (${selectedFish.currentValue})", fontWeight = FontWeight.Bold)
            }
        }
    }
}
