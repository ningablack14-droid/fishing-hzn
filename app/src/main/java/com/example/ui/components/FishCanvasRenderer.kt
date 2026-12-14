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
import com.example.model.FishPattern
import com.example.model.FishRarity
import com.example.model.FishShape
import com.example.model.FishSpecies
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawProceduralFish(
    species: FishSpecies,
    center: Offset,
    sizePx: Float,
    facingRight: Boolean,
    wagPhase: Float,
    headRemoved: Boolean = false,
    finsRemoved: Boolean = false,
    isSparklingClean: Boolean = false,
    isSliced: Boolean = false,
    isPlated: Boolean = false
) {
    val primary = Color(species.primaryColorHex)
    val secondary = Color(species.secondaryColorHex)
    val finColor = Color(species.finColorHex)

    withTransform({
        translate(center.x, center.y)
        if (!facingRight) {
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
        }
    }) {
        // Rarity aura for Rare / Epic / Legendary
        if (!isSliced && !isPlated && species.rarity.ordinal >= FishRarity.RARE.ordinal) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        species.rarity.color.copy(alpha = 0.38f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = sizePx * 0.95f
                ),
                radius = sizePx * 0.95f,
                center = Offset.Zero
            )
        }

        if (isPlated) {
            // Clean porcelain plate with lemon & herb garnish + neat golden-white fillets
            drawOval(
                color = Color(0xFFE8F1F5),
                topLeft = Offset(-sizePx * 0.85f, -sizePx * 0.55f),
                size = Size(sizePx * 1.7f, sizePx * 1.1f)
            )
            drawOval(
                color = Color(0xFFB3D9F2),
                topLeft = Offset(-sizePx * 0.72f, -sizePx * 0.44f),
                size = Size(sizePx * 1.44f, sizePx * 0.88f),
                style = Stroke(width = 3f)
            )
            // Three neat prepared fillets
            for (i in -1..1) {
                val fy = i * sizePx * 0.22f
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(primary, secondary)),
                    topLeft = Offset(-sizePx * 0.45f, fy - sizePx * 0.08f),
                    size = Size(sizePx * 0.72f, sizePx * 0.16f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
            // Lemon slice
            drawCircle(
                color = Color(0xFFFFE066),
                radius = sizePx * 0.16f,
                center = Offset(sizePx * 0.44f, -sizePx * 0.12f)
            )
            drawCircle(
                color = Color(0xFFFFF8D6),
                radius = sizePx * 0.11f,
                center = Offset(sizePx * 0.44f, -sizePx * 0.12f)
            )
            // Fresh green herb leaf
            drawOval(
                color = Color(0xFF2EC4B6),
                topLeft = Offset(sizePx * 0.32f, sizePx * 0.10f),
                size = Size(sizePx * 0.22f, sizePx * 0.11f)
            )
            return@withTransform
        }

        if (isSliced) {
            // Clean non-bloody neat culinary fillets arranged cleanly
            for (i in 0..3) {
                val xOff = -sizePx * 0.55f + i * sizePx * 0.34f
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(primary, secondary)),
                    topLeft = Offset(xOff, -sizePx * 0.24f),
                    size = Size(sizePx * 0.25f, sizePx * 0.48f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.45f),
                    topLeft = Offset(xOff + 4f, -sizePx * 0.18f),
                    size = Size(sizePx * 0.16f, sizePx * 0.07f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
            return@withTransform
        }

        val wag = sin(wagPhase.toDouble()).toFloat() * sizePx * 0.14f

        val (bodyW, bodyH) = when (species.shape) {
            FishShape.SLEEK -> sizePx * 0.92f to sizePx * 0.38f
            FishShape.ROUND -> sizePx * 0.78f to sizePx * 0.58f
            FishShape.RAY -> sizePx * 0.85f to sizePx * 0.76f
            FishShape.EEL -> sizePx * 1.18f to sizePx * 0.24f
            FishShape.SHARK -> sizePx * 1.05f to sizePx * 0.44f
            FishShape.PUFFER -> sizePx * 0.72f to sizePx * 0.68f
            FishShape.ANGLER -> sizePx * 0.82f to sizePx * 0.62f
            FishShape.SWORDFISH -> sizePx * 1.12f to sizePx * 0.36f
            FishShape.ORNATE -> sizePx * 0.76f to sizePx * 0.58f
            FishShape.SQUID -> sizePx * 0.94f to sizePx * 0.42f
            FishShape.TUNA -> sizePx * 0.96f to sizePx * 0.46f
            FishShape.LEVIATHAN -> sizePx * 1.16f to sizePx * 0.54f
        }

        // Tail fin
        if (!finsRemoved) {
            val tailPath = Path().apply {
                when (species.shape) {
                    FishShape.RAY -> {
                        moveTo(-bodyW * 0.4f, 0f)
                        lineTo(-bodyW * 0.85f, wag * 0.8f)
                        lineTo(-bodyW * 0.4f, bodyH * 0.07f)
                        close()
                    }
                    FishShape.SQUID -> {
                        // Tentacles at left
                        for (t in -2..2) {
                            moveTo(-bodyW * 0.32f, t * bodyH * 0.13f)
                            quadraticTo(
                                -bodyW * 0.58f,
                                t * bodyH * 0.18f + wag * 0.5f,
                                -bodyW * 0.76f,
                                t * bodyH * 0.12f - wag * 0.6f
                            )
                        }
                    }
                    else -> {
                        moveTo(-bodyW * 0.38f, 0f)
                        lineTo(-bodyW * 0.68f, -bodyH * 0.46f + wag)
                        quadraticTo(-bodyW * 0.55f, wag * 0.3f, -bodyW * 0.68f, bodyH * 0.46f + wag)
                        close()
                    }
                }
            }
            if (species.shape == FishShape.SQUID) {
                drawPath(tailPath, color = finColor, style = Stroke(width = sizePx * 0.07f, cap = StrokeCap.Round))
            } else {
                drawPath(tailPath, color = finColor)
            }

            // Dorsal & Pectoral fins
            val dorsalPath = Path().apply {
                when (species.shape) {
                    FishShape.SHARK, FishShape.LEVIATHAN -> {
                        moveTo(-bodyW * 0.08f, -bodyH * 0.42f)
                        lineTo(-bodyW * 0.24f, -bodyH * 0.95f)
                        lineTo(bodyW * 0.10f, -bodyH * 0.44f)
                        close()
                    }
                    FishShape.ORNATE -> {
                        moveTo(-bodyW * 0.28f, -bodyH * 0.34f)
                        quadraticTo(0f, -bodyH * 0.98f, bodyW * 0.18f, -bodyH * 0.35f)
                        close()
                    }
                    else -> {
                        moveTo(-bodyW * 0.18f, -bodyH * 0.36f)
                        quadraticTo(-bodyW * 0.02f, -bodyH * 0.76f, bodyW * 0.14f, -bodyH * 0.36f)
                        close()
                    }
                }
            }
            drawPath(dorsalPath, color = finColor.copy(alpha = 0.92f))
        }

        // Main body
        val bodyLeft = -bodyW * 0.45f
        val bodyWidth = if (headRemoved) bodyW * 0.70f else bodyW * 0.92f

        when (species.shape) {
            FishShape.RAY -> {
                val rayPath = Path().apply {
                    moveTo(bodyW * 0.45f, 0f)
                    quadraticTo(0f, -bodyH * 0.62f, -bodyW * 0.42f, 0f)
                    quadraticTo(0f, bodyH * 0.62f, bodyW * 0.45f, 0f)
                    close()
                }
                drawPath(
                    path = rayPath,
                    brush = Brush.verticalGradient(listOf(primary, secondary))
                )
            }
            FishShape.EEL -> {
                val eelPath = Path().apply {
                    moveTo(-bodyW * 0.45f, wag * 0.4f)
                    cubicTo(
                        -bodyW * 0.15f, -bodyH * 0.8f,
                        bodyW * 0.15f, bodyH * 0.8f,
                        if (headRemoved) bodyW * 0.22f else bodyW * 0.48f, 0f
                    )
                    cubicTo(
                        bodyW * 0.15f, bodyH * 1.25f,
                        -bodyW * 0.15f, -bodyH * 0.2f,
                        -bodyW * 0.45f, bodyH * 0.35f + wag * 0.4f
                    )
                    close()
                }
                drawPath(eelPath, brush = Brush.horizontalGradient(listOf(secondary, primary)))
            }
            else -> {
                drawOval(
                    brush = Brush.verticalGradient(listOf(primary, secondary)),
                    topLeft = Offset(bodyLeft, -bodyH * 0.48f),
                    size = Size(bodyWidth, bodyH * 0.96f)
                )
            }
        }

        // Swordfish bill
        if (species.shape == FishShape.SWORDFISH && !headRemoved) {
            val bill = Path().apply {
                moveTo(bodyW * 0.42f, -bodyH * 0.08f)
                lineTo(bodyW * 0.82f, 0f)
                lineTo(bodyW * 0.42f, bodyH * 0.08f)
                close()
            }
            drawPath(bill, color = finColor)
        }

        // Angler glowing lure
        if (species.shape == FishShape.ANGLER && !headRemoved) {
            val lureStart = Offset(bodyW * 0.22f, -bodyH * 0.40f)
            val lureEnd = Offset(bodyW * 0.56f, -bodyH * 0.32f)
            drawLine(
                color = secondary,
                start = lureStart,
                end = lureEnd,
                strokeWidth = 3f
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFF00F5D4), Color.Transparent)),
                radius = sizePx * 0.22f,
                center = lureEnd
            )
            drawCircle(
                color = Color(0xFFE0FFFF),
                radius = sizePx * 0.07f,
                center = lureEnd
            )
        }

        // Pattern overlay
        when (species.pattern) {
            FishPattern.STRIPED -> {
                for (s in -1..1) {
                    val sx = s * bodyWidth * 0.20f
                    drawLine(
                        color = secondary.copy(alpha = 0.72f),
                        start = Offset(sx, -bodyH * 0.34f),
                        end = Offset(sx - bodyWidth * 0.05f, bodyH * 0.34f),
                        strokeWidth = sizePx * 0.065f,
                        cap = StrokeCap.Round
                    )
                }
            }
            FishPattern.SPOTTED -> {
                val spots = listOf(
                    Offset(-bodyW * 0.14f, -bodyH * 0.12f),
                    Offset(0f, bodyH * 0.12f),
                    Offset(bodyW * 0.12f, -bodyH * 0.10f)
                )
                spots.forEach { pt ->
                    if (!headRemoved || pt.x < bodyW * 0.15f) {
                        drawCircle(color = secondary.copy(alpha = 0.78f), radius = sizePx * 0.065f, center = pt)
                    }
                }
            }
            FishPattern.BIOLUMINESCENT -> {
                for (g in -1..1) {
                    drawCircle(
                        color = secondary.copy(alpha = 0.85f),
                        radius = sizePx * 0.055f,
                        center = Offset(g * bodyW * 0.18f, 0f)
                    )
                }
            }
            FishPattern.GOLDEN -> {
                drawLine(
                    color = Color(0xFFFFF8D6).copy(alpha = 0.7f),
                    start = Offset(-bodyW * 0.25f, -bodyH * 0.18f),
                    end = Offset(bodyWidth * 0.22f, -bodyH * 0.18f),
                    strokeWidth = sizePx * 0.05f,
                    cap = StrokeCap.Round
                )
            }
            else -> Unit
        }

        // Side fin
        if (!finsRemoved && species.shape != FishShape.RAY && species.shape != FishShape.SQUID) {
            val sideFin = Path().apply {
                moveTo(0f, bodyH * 0.05f)
                lineTo(-bodyW * 0.16f, bodyH * 0.35f)
                lineTo(bodyW * 0.06f, bodyH * 0.24f)
                close()
            }
            drawPath(sideFin, color = finColor.copy(alpha = 0.85f))
        }

        // Eye & smile (hidden if head removed)
        if (!headRemoved) {
            val eyeX = bodyLeft + bodyWidth * 0.78f
            val eyeY = -bodyH * 0.10f
            drawCircle(color = Color.White, radius = sizePx * 0.085f, center = Offset(eyeX, eyeY))
            drawCircle(color = Color(0xFF0A192F), radius = sizePx * 0.048f, center = Offset(eyeX + 1.5f, eyeY))
            drawCircle(color = Color.White, radius = sizePx * 0.018f, center = Offset(eyeX + 2.5f, eyeY - 1.5f))
        }

        // Sparkle bubbles when cleaned in kitchen
        if (isSparklingClean) {
            val sparkles = listOf(
                Offset(-sizePx * 0.35f, -sizePx * 0.35f),
                Offset(sizePx * 0.25f, -sizePx * 0.38f),
                Offset(0f, sizePx * 0.34f)
            )
            sparkles.forEach { sp ->
                drawCircle(color = Color(0xFF56E6F2).copy(alpha = 0.75f), radius = sizePx * 0.06f, center = sp)
                drawCircle(color = Color.White, radius = sizePx * 0.025f, center = sp)
            }
        }
    }
}

@Composable
fun FishPreviewCanvas(
    species: FishSpecies,
    modifier: Modifier = Modifier,
    headRemoved: Boolean = false,
    finsRemoved: Boolean = false,
    isSparklingClean: Boolean = false,
    isSliced: Boolean = false,
    isPlated: Boolean = false
) {
    Canvas(modifier = modifier) {
        val fishSize = size.minDimension * 0.78f
        drawProceduralFish(
            species = species,
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            sizePx = fishSize,
            facingRight = true,
            wagPhase = 0.5f,
            headRemoved = headRemoved,
            finsRemoved = finsRemoved,
            isSparklingClean = isSparklingClean,
            isSliced = isSliced,
            isPlated = isPlated
        )
    }
}
