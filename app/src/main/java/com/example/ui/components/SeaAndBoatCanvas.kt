package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.model.ActiveFishEntity
import com.example.model.BoatDefinition
import com.example.model.BoatStyle
import com.example.model.DepthAmbience
import com.example.model.FishingPhase
import com.example.model.OceanDepthZone
import com.example.model.RockObstacle
import com.example.model.WaterParticle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawBoatOnSurface(
    boat: BoatDefinition,
    boatVisualTier: Int,
    centerX: Float,
    waterLineY: Float,
    bobOffset: Float,
    tiltDeg: Float,
    scaleMultiplier: Float = 1.0f
) {
    val hullPrimary = Color(boat.hullPrimaryHex)
    val hullSecondary = Color(boat.hullSecondaryHex)
    val cabinColor = Color(boat.cabinHex)
    val accent = Color(boat.accentHex)
    val s = boat.scaleFactor * scaleMultiplier * (1f + (boatVisualTier - 1) * 0.025f)

    withTransform({
        translate(centerX, waterLineY + bobOffset)
        rotate(tiltDeg, pivot = Offset.Zero)
    }) {
        val hullW = 128f * s
        val hullH = 34f * s

        // Boat shadow on water
        drawOval(
            color = Color(0x44001424),
            topLeft = Offset(-hullW * 0.52f, hullH * 0.1f),
            size = Size(hullW * 1.04f, hullH * 0.55f)
        )

        // Cabin or canopy depending on boat style
        when (boat.style) {
            BoatStyle.WOODEN_ROWBOAT -> {
                // Wooden bench + small crate
                drawRoundRect(
                    color = cabinColor,
                    topLeft = Offset(-hullW * 0.22f, -hullH * 0.55f),
                    size = Size(hullW * 0.44f, hullH * 0.35f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
            BoatStyle.PAINTED_SKIFF -> {
                // Sun canopy
                drawLine(cabinColor, Offset(-hullW * 0.25f, -hullH * 0.2f), Offset(-hullW * 0.25f, -hullH * 1.1f), 4f)
                drawLine(cabinColor, Offset(hullW * 0.2f, -hullH * 0.2f), Offset(hullW * 0.2f, -hullH * 1.1f), 4f)
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(-hullW * 0.3f, -hullH * 1.25f),
                    size = Size(hullW * 0.58f, hullH * 0.24f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
            BoatStyle.SPEED_CUTTER, BoatStyle.FISHING_YACHT -> {
                val cabinPath = Path().apply {
                    moveTo(-hullW * 0.28f, -hullH * 0.2f)
                    lineTo(-hullW * 0.18f, -hullH * 1.05f)
                    lineTo(hullW * 0.16f, -hullH * 1.05f)
                    lineTo(hullW * 0.28f, -hullH * 0.2f)
                    close()
                }
                drawPath(cabinPath, color = cabinColor)
                // Glass window
                drawRoundRect(
                    color = Color(0xFF90E0EF),
                    topLeft = Offset(-hullW * 0.10f, -hullH * 0.90f),
                    size = Size(hullW * 0.26f, hullH * 0.42f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            }
            BoatStyle.DEEP_TRAWLER, BoatStyle.ROYAL_GOLDEN_YACHT -> {
                // Two-deck bridge + crane
                drawRoundRect(
                    color = cabinColor,
                    topLeft = Offset(-hullW * 0.30f, -hullH * 1.15f),
                    size = Size(hullW * 0.50f, hullH * 0.95f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = Color(0xFFBDF7FF),
                    topLeft = Offset(-hullW * 0.18f, -hullH * 0.98f),
                    size = Size(hullW * 0.32f, hullH * 0.36f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                // Royal mast / crane arm
                drawLine(
                    color = accent,
                    start = Offset(-hullW * 0.28f, -hullH * 1.15f),
                    end = Offset(-hullW * 0.42f, -hullH * 1.75f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Visual Gear Upgrades from Boat Upgrade Tier (1..8)
        if (boatVisualTier >= 2) {
            // Fish bucket rack on deck
            drawRoundRect(
                color = Color(0xFF2EC4B6),
                topLeft = Offset(-hullW * 0.38f, -hullH * 0.65f),
                size = Size(18f * s, 16f * s),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
        if (boatVisualTier >= 4) {
            // Radar mast & spinning dish
            drawLine(
                color = Color(0xFFE0FBFC),
                start = Offset(0f, -hullH * 1.0f),
                end = Offset(0f, -hullH * 1.55f),
                strokeWidth = 3.5f
            )
            drawArc(
                color = accent,
                startAngle = -35f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(-10f, -hullH * 1.72f),
                size = Size(20f, 16f),
                style = Stroke(width = 3.5f)
            )
        }
        if (boatVisualTier >= 6) {
            // Twin searchlights
            drawCircle(
                color = Color(0xFFFFE57F),
                radius = 5f * s,
                center = Offset(hullW * 0.22f, -hullH * 1.1f)
            )
        }

        // Main Hull
        val hullPath = Path().apply {
            moveTo(-hullW * 0.48f, -hullH * 0.25f)
            lineTo(hullW * 0.54f, -hullH * 0.32f)
            quadraticTo(hullW * 0.46f, hullH * 0.48f, hullW * 0.22f, hullH * 0.48f)
            lineTo(-hullW * 0.34f, hullH * 0.48f)
            quadraticTo(-hullW * 0.50f, hullH * 0.25f, -hullW * 0.48f, -hullH * 0.25f)
            close()
        }
        drawPath(
            path = hullPath,
            brush = Brush.verticalGradient(listOf(hullPrimary, hullSecondary))
        )
        // Accent stripe along hull
        drawLine(
            color = accent,
            start = Offset(-hullW * 0.43f, 0f),
            end = Offset(hullW * 0.46f, -hullH * 0.05f),
            strokeWidth = 4f * s,
            cap = StrokeCap.Round
        )

        // Fisherman character sitting in boat
        val fisherX = hullW * 0.24f
        val fisherY = -hullH * 0.58f
        drawCircle(color = Color(0xFFFFCB9A), radius = 8.5f * s, center = Offset(fisherX, fisherY))
        // Sun hat
        drawArc(
            color = Color(0xFFFFB703),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(fisherX - 11f * s, fisherY - 12f * s),
            size = Size(22f * s, 12f * s)
        )
        drawLine(
            color = Color(0xFFFB8500),
            start = Offset(fisherX - 14f * s, fisherY - 6f * s),
            end = Offset(fisherX + 14f * s, fisherY - 6f * s),
            strokeWidth = 3f * s,
            cap = StrokeCap.Round
        )

        // Fishing Rod extending from boat
        drawLine(
            color = Color(0xFFFFD166),
            start = Offset(fisherX + 5f * s, fisherY + 4f * s),
            end = Offset(hullW * 0.62f, -hullH * 1.15f),
            strokeWidth = 4f * s,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun BoatPreviewCanvas(
    boat: BoatDefinition,
    boatVisualTier: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0A3D62), Color(0xFF14749E), Color(0xFF0E5A82))
            )
        )
        val waterY = size.height * 0.68f
        drawRect(
            color = Color(0xFF168AAD),
            topLeft = Offset(0f, waterY),
            size = Size(size.width, size.height - waterY)
        )
        drawBoatOnSurface(
            boat = boat,
            boatVisualTier = boatVisualTier,
            centerX = size.width * 0.5f,
            waterLineY = waterY,
            bobOffset = 0f,
            tiltDeg = -1.5f,
            scaleMultiplier = (size.minDimension / 170f).coerceIn(0.65f, 1.15f)
        )
    }
}

fun DrawScope.drawDepthEnvironment(
    depth: OceanDepthZone,
    waterTopY: Float,
    waveTime: Float
) {
    val waterH = size.height - waterTopY
    // Deep water gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(depth.topWaterColorHex), Color(depth.bottomWaterColorHex)),
            startY = waterTopY,
            endY = size.height
        ),
        topLeft = Offset(0f, waterTopY),
        size = Size(size.width, waterH)
    )

    // Light rays from surface
    val rayColor = Color(depth.lightRayColorHex)
    for (i in 0..3) {
        val rx = size.width * (0.14f + i * 0.24f) + sin(waveTime * 0.4f + i) * 16f
        val rayPath = Path().apply {
            moveTo(rx, waterTopY)
            lineTo(rx + 42f, waterTopY)
            lineTo(rx + 120f, waterTopY + waterH * 0.72f)
            lineTo(rx - 20f, waterTopY + waterH * 0.72f)
            close()
        }
        drawPath(rayPath, brush = Brush.verticalGradient(listOf(rayColor, Color.Transparent), waterTopY, waterTopY + waterH * 0.72f))
    }

    // Special ambient scenery per depth
    when (depth.ambience) {
        DepthAmbience.KELP, DepthAmbience.SUNBEAMS -> {
            for (k in 0..5) {
                val kx = size.width * (0.08f + k * 0.17f)
                val sway = sin(waveTime * 1.4f + k) * 14f
                val kelpPath = Path().apply {
                    moveTo(kx, size.height)
                    quadraticTo(kx + sway, size.height - 70f, kx - sway * 0.7f, size.height - 135f)
                }
                drawPath(kelpPath, color = Color(0x552EC4B6), style = Stroke(width = 10f, cap = StrokeCap.Round))
            }
        }
        DepthAmbience.SUNKEN_WRECK -> {
            val wreckPath = Path().apply {
                moveTo(size.width * 0.15f, size.height - 10f)
                lineTo(size.width * 0.35f, size.height - 95f)
                lineTo(size.width * 0.72f, size.height - 55f)
                lineTo(size.width * 0.80f, size.height - 10f)
                close()
            }
            drawPath(wreckPath, color = Color(0x33000000))
        }
        DepthAmbience.VOLCANIC_VENTS -> {
            for (v in 0..2) {
                val vx = size.width * (0.22f + v * 0.28f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0x66FF5900), Color.Transparent)),
                    radius = 90f,
                    center = Offset(vx, size.height - 10f)
                )
            }
        }
        DepthAmbience.CRYSTAL_CAVERNS, DepthAmbience.ABYSSAL_GOLD -> {
            val crystalColor = if (depth.ambience == DepthAmbience.ABYSSAL_GOLD) Color(0x44FFB703) else Color(0x4456E6F2)
            for (c in 0..4) {
                val cx = size.width * (0.12f + c * 0.19f)
                val ch = 55f + (c % 2) * 35f
                val crystal = Path().apply {
                    moveTo(cx - 14f, size.height)
                    lineTo(cx, size.height - ch)
                    lineTo(cx + 14f, size.height)
                    close()
                }
                drawPath(crystal, color = crystalColor)
            }
        }
        else -> {
            // Coral mounds at seabed
            for (m in 0..4) {
                drawCircle(
                    color = Color(depth.particleColorHex).copy(alpha = 0.15f),
                    radius = 48f + (m % 2) * 18f,
                    center = Offset(size.width * (0.1f + m * 0.2f), size.height)
                )
            }
        }
    }
}

fun DrawScope.drawRockObstacle(rock: RockObstacle, waterTopY: Float) {
    val waterH = size.height - waterTopY
    val cx = rock.xNorm * size.width
    val cy = waterTopY + rock.yNorm * waterH
    val r = rock.radiusNorm * size.minDimension

    val rockPath = Path().apply {
        moveTo(cx - r * 0.95f, cy + r * 0.35f)
        lineTo(cx - r * 0.72f, cy - r * 0.55f)
        lineTo(cx - r * 0.12f, cy - r * 0.92f)
        lineTo(cx + r * 0.62f, cy - r * 0.62f)
        lineTo(cx + r * 0.96f, cy + r * 0.22f)
        lineTo(cx + r * 0.45f, cy + r * 0.85f)
        lineTo(cx - r * 0.45f, cy + r * 0.78f)
        close()
    }
    drawPath(
        path = rockPath,
        brush = Brush.verticalGradient(
            listOf(Color(0xFF4A5759), Color(0xFF2B2D42)),
            startY = cy - r,
            endY = cy + r
        )
    )
    // Subtle coral danger rim so rocks are clear to dodge
    drawPath(
        path = rockPath,
        color = Color(0x88FF6B6B),
        style = Stroke(width = 2.5f)
    )
    // Highlight facet
    drawCircle(
        color = Color(0x33FFFFFF),
        radius = r * 0.28f,
        center = Offset(cx - r * 0.22f, cy - r * 0.35f)
    )
}

fun DrawScope.drawSeaSurfaceAndFishingScene(
    depth: OceanDepthZone,
    boat: BoatDefinition,
    boatVisualTier: Int,
    fishingPhase: FishingPhase,
    hookXNorm: Float,
    hookYNorm: Float,
    activeFish: List<ActiveFishEntity>,
    rocks: List<RockObstacle>,
    particles: List<WaterParticle>,
    waveTime: Float
) {
    val waterTopY = size.height * 0.23f
    val waterH = size.height - waterTopY

    // Sky gradient matching depth atmosphere
    val isDeepAtmosphere = depth.index >= 8
    val skyTop = if (isDeepAtmosphere) Color(0xFF0A1628) else Color(0xFF1A759F)
    val skyBottom = if (isDeepAtmosphere) Color(0xFF1D3557) else Color(0xFF76C893).copy(alpha = 0.25f).let { Color(0xFF72DDF7) }

    drawRect(
        brush = Brush.verticalGradient(listOf(skyTop, skyBottom), 0f, waterTopY + 12f),
        size = Size(size.width, waterTopY + 12f)
    )

    // Sun or Moon
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                if (isDeepAtmosphere) Color(0xFFE0FBFC) else Color(0xFFFFE066),
                Color.Transparent
            )
        ),
        radius = 48f,
        center = Offset(size.width * 0.18f, waterTopY * 0.38f)
    )

    // Soft clouds
    for (c in 0..2) {
        val cloudX = ((size.width * (0.28f + c * 0.32f) + waveTime * 8f) % (size.width + 120f)) - 60f
        val cloudY = waterTopY * (0.24f + (c % 2) * 0.16f)
        drawOval(
            color = Color.White.copy(alpha = if (isDeepAtmosphere) 0.14f else 0.45f),
            topLeft = Offset(cloudX, cloudY),
            size = Size(76f, 24f)
        )
    }

    // Underwater background & scenery
    drawDepthEnvironment(depth, waterTopY, waveTime)

    // Back wave layer
    val backWave = Path().apply {
        moveTo(0f, waterTopY)
        var x = 0f
        while (x <= size.width + 16f) {
            val y = waterTopY + sin(x * 0.02f + waveTime * 1.8f) * 5f
            lineTo(x, y)
            x += 16f
        }
        lineTo(size.width, waterTopY + 24f)
        lineTo(0f, waterTopY + 24f)
        close()
    }
    drawPath(backWave, color = Color(depth.topWaterColorHex).copy(alpha = 0.72f))

    // Boat floating gently on center wave
    val boatCenterX = size.width * 0.5f
    val bob = sin(waveTime * 2.1f) * 4.5f
    val tilt = cos(waveTime * 2.1f) * 2.4f
    val boatScale = (size.width / 420f).coerceIn(0.8f, 1.2f)
    drawBoatOnSurface(
        boat = boat,
        boatVisualTier = boatVisualTier,
        centerX = boatCenterX,
        waterLineY = waterTopY + 2f,
        bobOffset = bob,
        tiltDeg = tilt,
        scaleMultiplier = boatScale
    )

    // Front wave foam crest
    val frontWave = Path().apply {
        moveTo(0f, waterTopY + 6f)
        var x = 0f
        while (x <= size.width + 16f) {
            val y = waterTopY + 6f + cos(x * 0.025f - waveTime * 2.3f) * 4.5f
            lineTo(x, y)
            x += 16f
        }
    }
    drawPath(frontWave, color = Color(0x99EBF8FF), style = Stroke(width = 3.5f, cap = StrokeCap.Round))

    // Rocks (Depth 3+)
    rocks.forEach { rock ->
        drawRockObstacle(rock, waterTopY)
    }

    // Swimming Fish (and Hooked Fish)
    activeFish.forEach { fish ->
        val fx = fish.xNorm * size.width
        val fy = waterTopY + fish.yNorm * waterH + sin(waveTime * 3.2f + fish.phaseOffset) * 3.5f
        val sizeScale = (fish.species.baseLengthCm / 40.0).toFloat().coerceIn(0.75f, 1.65f)
        val pxSize = (36f * sizeScale * (size.width / 420f).coerceIn(0.85f, 1.25f)).coerceIn(28f, 76f)
        drawProceduralFish(
            species = fish.species,
            center = Offset(fx, fy),
            sizePx = pxSize,
            facingRight = fish.speedX >= 0f,
            wagPhase = waveTime * 6f + fish.phaseOffset
        )
    }

    // Fishing Line & Hook
    if (fishingPhase != FishingPhase.IDLE) {
        val rodTipX = boatCenterX + 76f * boat.scaleFactor * boatScale
        val rodTipY = waterTopY + bob - 38f * boat.scaleFactor * boatScale
        val hx = hookXNorm * size.width
        val hy = waterTopY + hookYNorm * waterH

        val linePath = Path().apply {
            moveTo(rodTipX, rodTipY)
            quadraticTo(
                (rodTipX + hx) * 0.5f,
                (rodTipY + hy) * 0.45f,
                hx,
                hy
            )
        }
        drawPath(
            path = linePath,
            color = Color(0xFFE0FBFC).copy(alpha = 0.88f),
            style = Stroke(width = 2.6f, cap = StrokeCap.Round)
        )

        // Hook
        drawCircle(color = Color(0xFFFFD166), radius = 4.5f, center = Offset(hx, hy))
        drawArc(
            color = Color(0xFFE0FBFC),
            startAngle = 0f,
            sweepAngle = 210f,
            useCenter = false,
            topLeft = Offset(hx - 7f, hy),
            size = Size(14f, 16f),
            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
        )
    }

    // Water particles & catch sparkles
    particles.forEach { p ->
        val px = p.xNorm * size.width
        val py = waterTopY + p.yNorm * waterH
        val lifeRatio = 1f - (p.ageSec / p.maxAgeSec).coerceIn(0f, 1f)
        drawCircle(
            color = Color(p.colorHex).copy(alpha = p.alpha * lifeRatio),
            radius = p.radius,
            center = Offset(px, py)
        )
    }
}
