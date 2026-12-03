package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Currencies
import com.example.data.model.Currency
import com.example.ui.theme.CyberBorderGlow
import com.example.ui.theme.CyberBorderSubtle
import com.example.ui.theme.CyberCardSurface
import com.example.ui.theme.CyberDarkSurface
import com.example.ui.theme.CyberElectricPurple
import com.example.ui.theme.CyberGlitchRed
import com.example.ui.theme.CyberNeonCyan
import com.example.ui.theme.CyberNeonLime
import com.example.ui.theme.CyberSynthPink
import com.example.ui.theme.CyberVoidBlack
import com.example.ui.theme.CyberWarningAmber
import com.example.ui.theme.PlayStationBlue
import com.example.ui.theme.SteamBlue
import com.example.ui.theme.SteamNavy
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextHighEmphasis
import com.example.ui.theme.TextMediumEmphasis
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Clean Steam-style Section Title with crisp typography and subtle Steam accent
 */
@Composable
fun GlitchText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    enableGlitchAnimation: Boolean = false,
    glitchIntensity: Float = 0f
) {
    Text(
        text = text,
        style = style.copy(
            color = TextHighEmphasis,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        ),
        modifier = modifier.testTag("glitch_text_box")
    )
}

/**
 * Natural Steam-style Game Card with subtle border and elevation
 */
@Composable
fun ParallaxCyberCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color = CyberBorderSubtle,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(8.dp)

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = CyberCardSurface),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .testTag("parallax_cyber_card")
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

/**
 * High-performance clean surface (Scanlines eliminated for natural Steam look)
 */
@Composable
fun ScanlineOverlay(
    modifier: Modifier = Modifier,
    scanlineColor: Color = Color.Transparent
) {
    // Pure clean display - no retro scanline artifacts
}

/**
 * Interactive 6-Axis GamingDNA Radar Chart with animated polygon and vertex glow
 */
@Composable
fun DnaRadarChart(
    stats: Map<String, Float>, // Normalized 0.0f - 1.0f
    modifier: Modifier = Modifier,
    chartColor: Color = CyberNeonCyan
) {
    val statKeys = listOf(
        "Reflexes",
        "Strategy",
        "Narrative",
        "Grinding",
        "Creativity",
        "Competition"
    )

    val animatedProgress = remember { Animatable(0f) }
    LaunchedEffect(stats) {
        animatedProgress.snapTo(0f)
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = modifier
            .testTag("dna_radar_chart")
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = (minOf(size.width, size.height) / 2f) * 0.78f
            val count = statKeys.size
            val angleStep = (2 * PI / count).toFloat()

            // Draw concentric web rings
            for (level in 1..4) {
                val levelRadius = maxRadius * (level / 4f)
                val ringPath = Path()
                for (i in 0 until count) {
                    val angle = -PI.toFloat() / 2f + i * angleStep
                    val x = center.x + levelRadius * cos(angle)
                    val y = center.y + levelRadius * sin(angle)
                    if (i == 0) ringPath.moveTo(x, y) else ringPath.lineTo(x, y)
                }
                ringPath.close()
                drawPath(
                    path = ringPath,
                    color = CyberBorderSubtle.copy(alpha = 0.6f),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }

            // Draw radial axis spokes
            for (i in 0 until count) {
                val angle = -PI.toFloat() / 2f + i * angleStep
                val endX = center.x + maxRadius * cos(angle)
                val endY = center.y + maxRadius * sin(angle)
                drawLine(
                    color = CyberBorderSubtle,
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = 1.2.dp.toPx()
                )
            }

            // Draw DNA polygon
            val dnaPath = Path()
            val pointList = mutableListOf<Offset>()
            for (i in 0 until count) {
                val key = statKeys[i]
                val statValue = (stats[key] ?: 0.5f) * animatedProgress.value
                val currentRadius = maxRadius * statValue.coerceIn(0.1f, 1.0f)
                val angle = -PI.toFloat() / 2f + i * angleStep
                val px = center.x + currentRadius * cos(angle)
                val py = center.y + currentRadius * sin(angle)
                pointList.add(Offset(px, py))
                if (i == 0) dnaPath.moveTo(px, py) else dnaPath.lineTo(px, py)
            }
            dnaPath.close()

            // Fill DNA polygon with glowing cyber gradient
            drawPath(
                path = dnaPath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        chartColor.copy(alpha = 0.55f),
                        CyberElectricPurple.copy(alpha = 0.35f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxRadius
                ),
                style = Fill
            )

            // Outline
            drawPath(
                path = dnaPath,
                color = chartColor,
                style = Stroke(width = 2.5.dp.toPx())
            )

            // Draw glowing vertex points
            pointList.forEach { pt ->
                drawCircle(
                    color = CyberVoidBlack,
                    radius = 5.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = chartColor,
                    radius = 3.5.dp.toPx(),
                    center = pt
                )
            }
        }

        // Overlay Stat Labels around vertices
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top: Reflexes
            StatBadge(label = statKeys[0], value = stats[statKeys[0]] ?: 0.5f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Competition & Creativity
                StatBadge(label = statKeys[5], value = stats[statKeys[5]] ?: 0.5f)
                // Right: Strategy & Narrative
                StatBadge(label = statKeys[1], value = stats[statKeys[1]] ?: 0.5f)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatBadge(label = statKeys[4], value = stats[statKeys[4]] ?: 0.5f)
                StatBadge(label = statKeys[2], value = stats[statKeys[2]] ?: 0.5f)
            }
            // Bottom: Grinding
            StatBadge(label = statKeys[3], value = stats[statKeys[3]] ?: 0.5f)
        }
    }
}

@Composable
private fun StatBadge(label: String, value: Float) {
    Surface(
        color = CyberDarkSurface.copy(alpha = 0.85f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, CyberBorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                color = TextMediumEmphasis
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black
                ),
                color = CyberNeonCyan
            )
        }
    }
}

/**
 * 12-Month Interactive Historical Price Trend Curve with Seasonality Heatmap
 */
@Composable
fun PriceTrendChart(
    msrp: Double,
    currentPrice: Double,
    historicalLowest: Double,
    lowestMonth: String,
    monthlyPrices: List<Double>, // 12 values Jan-Dec
    modifier: Modifier = Modifier,
    currency: Currency = Currencies.USD
) {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val prices = if (monthlyPrices.size == 12) monthlyPrices else List(12) { msrp * 0.8 }

    val minPrice = (prices.minOrNull() ?: historicalLowest).coerceAtMost(historicalLowest) * 0.9
    val maxPrice = (prices.maxOrNull() ?: msrp).coerceAtLeast(msrp) * 1.05

    Column(
        modifier = modifier
            .testTag("price_trend_chart")
            .background(CyberDarkSurface, RoundedCornerShape(12.dp))
            .border(1.dp, CyberBorderSubtle, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.TrendingDown,
                    contentDescription = null,
                    tint = CyberNeonLime,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "HISTORICAL PRICE CYCLE",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextHighEmphasis
                )
            }
            Surface(
                color = CyberNeonLime.copy(alpha = 0.15f),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, CyberNeonLime.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "LOWEST: ${Currencies.format(historicalLowest, currency)} ($lowestMonth)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberNeonLime,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Price Chart Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val chartWidth = size.width
                val chartHeight = size.height - 20.dp.toPx()
                val stepX = chartWidth / (prices.size - 1)

                fun priceToY(price: Double): Float {
                    val normalized = ((price - minPrice) / (maxPrice - minPrice)).toFloat()
                    return chartHeight - (normalized * chartHeight)
                }

                // Draw MSRP baseline dashed line
                val msrpY = priceToY(msrp)
                drawLine(
                    color = TextDisabled.copy(alpha = 0.6f),
                    start = Offset(0f, msrpY),
                    end = Offset(chartWidth, msrpY),
                    strokeWidth = 1.dp.toPx()
                )

                // Highlight predicted deep sale seasons (June/July Steam Summer & Nov/Dec Winter/Black Friday)
                val juneX = stepX * 5
                val julyX = stepX * 6
                val novX = stepX * 10
                val decX = stepX * 11

                drawRect(
                    color = CyberNeonLime.copy(alpha = 0.08f),
                    topLeft = Offset(juneX, 0f),
                    size = androidx.compose.ui.geometry.Size(stepX * 1.5f, chartHeight)
                )
                drawRect(
                    color = CyberNeonCyan.copy(alpha = 0.08f),
                    topLeft = Offset(novX, 0f),
                    size = androidx.compose.ui.geometry.Size(stepX * 1.5f, chartHeight)
                )

                // Build Price Curve Path
                val curvePath = Path()
                val fillPath = Path()
                val points = mutableListOf<Offset>()

                prices.forEachIndexed { index, price ->
                    val x = index * stepX
                    val y = priceToY(price)
                    points.add(Offset(x, y))
                    if (index == 0) {
                        curvePath.moveTo(x, y)
                        fillPath.moveTo(x, chartHeight)
                        fillPath.lineTo(x, y)
                    } else {
                        val prev = points[index - 1]
                        val cx = (prev.x + x) / 2f
                        curvePath.cubicTo(cx, prev.y, cx, y, x, y)
                        fillPath.cubicTo(cx, prev.y, cx, y, x, y)
                    }
                }
                fillPath.lineTo(chartWidth, chartHeight)
                fillPath.close()

                // Area Gradient
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            CyberNeonCyan.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = chartHeight
                    )
                )

                // Stroke
                drawPath(
                    path = curvePath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            CyberNeonCyan,
                            CyberElectricPurple,
                            CyberNeonLime,
                            CyberSynthPink
                        )
                    ),
                    style = Stroke(width = 3.dp.toPx())
                )

                // Point Dots
                points.forEachIndexed { idx, pt ->
                    val isLowest = prices[idx] <= historicalLowest * 1.05
                    drawCircle(
                        color = CyberVoidBlack,
                        radius = (if (isLowest) 6.dp else 4.dp).toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = if (isLowest) CyberNeonLime else CyberNeonCyan,
                        radius = (if (isLowest) 4.5.dp else 2.5.dp).toPx(),
                        center = pt
                    )
                }
            }
        }

        // Month Labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            months.forEachIndexed { index, m ->
                val isHotMonth = index in listOf(5, 6, 10, 11)
                Text(
                    text = m,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = if (isHotMonth) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (isHotMonth) CyberNeonCyan else TextDisabled
                )
            }
        }
    }
}

/**
 * Steam Badge / Pill component with natural gaming slate accents
 */
@Composable
fun CyberBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = CyberNeonCyan,
    backgroundColor: Color = CyberDarkSurface,
    icon: (@Composable () -> Unit)? = null
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.3.sp
                ),
                color = color
            )
        }
    }
}

/**
 * Steam-style Action Button with smooth feedback and clean rounded geometry
 */
@Composable
fun CyberButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primaryColor: Color = CyberNeonCyan,
    icon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(6.dp),
        color = if (enabled) primaryColor.copy(alpha = 0.25f) else CyberDarkSurface,
        border = BorderStroke(1.dp, if (enabled) primaryColor.copy(alpha = 0.8f) else CyberBorderSubtle),
        modifier = modifier
            .testTag("cyber_button")
            .height(44.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = if (enabled) TextHighEmphasis else TextDisabled
            )
        }
    }
}
