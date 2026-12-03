package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Currencies
import com.example.data.model.Currency
import com.example.data.model.GameItem
import com.example.ui.theme.SteamAccent
import com.example.ui.theme.SteamBlueLight
import com.example.ui.theme.SteamBorder
import com.example.ui.theme.SteamBorderSubtle
import com.example.ui.theme.SteamDarkBg
import com.example.ui.theme.SteamGreenDiscount
import com.example.ui.theme.SteamGreenHighlight
import com.example.ui.theme.SteamHeaderBg
import com.example.ui.theme.SteamSaleAmber
import com.example.ui.theme.SteamSurface
import com.example.ui.theme.SteamSurfaceLight
import com.example.ui.theme.SteamTextDim
import com.example.ui.theme.SteamTextMuted
import com.example.ui.theme.SteamTextWhite
import kotlin.math.roundToInt

enum class TrendTimeframe(val label: String, val pointCount: Int) {
    ONE_MONTH("1M", 4),
    THREE_MONTHS("3M", 6),
    SIX_MONTHS("6M", 8),
    ONE_YEAR("1Y / ALL", 12)
}

/**
 * Interactive D3/Recharts-style Historical Price Trend Visualizer
 * Features real-time touch/drag scrubbing tooltips, seasonal sale highlights,
 * MSRP & All-Time Low baseline markers, and multiple timeframe slicing.
 */
@Composable
fun PriceTrendGraph(
    game: GameItem,
    currency: Currency = Currencies.USD,
    targetAlertPrice: Double? = null,
    modifier: Modifier = Modifier
) {
    val allMonths = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val seasonalEvents = mapOf(
        2 to "Steam Spring Sale",
        5 to "Steam Summer Sale",
        9 to "Steam Autumn Sale",
        11 to "Steam Winter Sale"
    )

    var selectedTimeframe by remember { mutableStateOf(TrendTimeframe.ONE_YEAR) }
    var scrubbedIndex by remember { mutableStateOf<Int?>(null) }
    var touchX by remember { mutableFloatStateOf(0f) }

    // Slice monthly prices by selected timeframe
    val rawPrices = if (game.monthlyPrices.size == 12) game.monthlyPrices else List(12) { game.currentPrice }
    val displayPrices = remember(selectedTimeframe, rawPrices) {
        val count = selectedTimeframe.pointCount
        val start = (12 - count).coerceAtLeast(0)
        rawPrices.subList(start, 12)
    }
    val displayMonths = remember(selectedTimeframe) {
        val count = selectedTimeframe.pointCount
        val start = (12 - count).coerceAtLeast(0)
        allMonths.subList(start, 12)
    }

    val msrp = game.originalPrice
    val current = game.currentPrice
    val lowestRecorded = game.prediction.expectedLowestPrice.coerceAtMost(displayPrices.minOrNull() ?: current)
    val avgPrice = if (displayPrices.isNotEmpty()) displayPrices.average() else current

    val minScale = (displayPrices.minOrNull() ?: lowestRecorded).coerceAtMost(lowestRecorded) * 0.85
    val maxScale = (displayPrices.maxOrNull() ?: msrp).coerceAtLeast(msrp) * 1.08

    Surface(
        color = SteamHeaderBg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, SteamBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("price_trend_graph")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Title & Timeframe Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ShowChart,
                        contentDescription = null,
                        tint = SteamBlueLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "HISTORICAL PRICE TREND",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = SteamTextWhite
                    )
                }

                // Timeframe pills (1M, 3M, 6M, 1Y)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TrendTimeframe.values().forEach { tf ->
                        val isSelected = selectedTimeframe == tf
                        Surface(
                            onClick = {
                                selectedTimeframe = tf
                                scrubbedIndex = null
                            },
                            shape = RoundedCornerShape(4.dp),
                            color = if (isSelected) SteamSurfaceLight else SteamDarkBg,
                            border = BorderStroke(1.dp, if (isSelected) SteamBlueLight else SteamBorderSubtle),
                            modifier = Modifier.testTag("timeframe_${tf.name.lowercase()}")
                        ) {
                            Text(
                                text = tf.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isSelected) SteamBlueLight else SteamTextMuted,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // KPI Summary Row: Current vs Low vs Avg
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SteamDarkBg, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("CURRENT PRICE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = SteamTextDim)
                    Text(
                        text = Currencies.format(current, currency),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                        color = if (game.discountPercent > 0) SteamGreenHighlight else SteamTextWhite
                    )
                }

                Column {
                    Text("ALL-TIME LOW", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = SteamTextDim)
                    Text(
                        text = Currencies.format(lowestRecorded, currency),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                        color = SteamGreenHighlight
                    )
                }

                Column {
                    Text("12-MO AVERAGE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = SteamTextDim)
                    Text(
                        text = Currencies.format(avgPrice, currency),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                        color = SteamTextMuted
                    )
                }

                Column {
                    Text("RETAIL MSRP", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = SteamTextDim)
                    Text(
                        text = Currencies.format(msrp, currency),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                        color = SteamTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Interactive Canvas Area (D3/Recharts interactive curve)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(SteamDarkBg)
                    .pointerInput(displayPrices) {
                        detectTapGestures(
                            onPress = { offset ->
                                val stepX = size.width / (displayPrices.size - 1).coerceAtLeast(1)
                                val idx = (offset.x / stepX).roundToInt().coerceIn(0, displayPrices.size - 1)
                                scrubbedIndex = idx
                                touchX = offset.x
                            }
                        )
                    }
                    .pointerInput(displayPrices) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val stepX = size.width / (displayPrices.size - 1).coerceAtLeast(1)
                                val idx = (offset.x / stepX).roundToInt().coerceIn(0, displayPrices.size - 1)
                                scrubbedIndex = idx
                                touchX = offset.x
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val stepX = size.width / (displayPrices.size - 1).coerceAtLeast(1)
                                val idx = (change.position.x / stepX).roundToInt().coerceIn(0, displayPrices.size - 1)
                                scrubbedIndex = idx
                                touchX = change.position.x.coerceIn(0f, size.width.toFloat())
                            },
                            onDragEnd = {
                                // Keep last touched state or clear on tap outside
                            }
                        )
                    }
            ) {
                val chartWidth = constraints.maxWidth.toFloat()
                val chartHeight = constraints.maxHeight.toFloat()
                val bottomPadding = 24.dp.value * 2.5f
                val effectiveHeight = chartHeight - bottomPadding

                Canvas(modifier = Modifier.fillMaxSize()) {
                    fun priceToY(price: Double): Float {
                        val norm = ((price - minScale) / (maxScale - minScale)).toFloat()
                        return (effectiveHeight - (norm * effectiveHeight)).coerceIn(10f, effectiveHeight)
                    }

                    val stepX = chartWidth / (displayPrices.size - 1).coerceAtLeast(1)

                    // Draw Horizontal Price Gridlines (4 levels)
                    val gridLevels = 4
                    for (i in 0..gridLevels) {
                        val fraction = i / gridLevels.toFloat()
                        val y = effectiveHeight * fraction
                        drawLine(
                            color = SteamBorderSubtle.copy(alpha = 0.5f),
                            start = Offset(0f, y),
                            end = Offset(chartWidth, y),
                            strokeWidth = 1f
                        )
                    }

                    // Draw Seasonal Sale background shading
                    displayMonths.forEachIndexed { idx, m ->
                        val globalMonthIdx = allMonths.indexOf(m)
                        if (seasonalEvents.containsKey(globalMonthIdx)) {
                            val startX = (idx - 0.4f) * stepX
                            val width = stepX * 0.8f
                            drawRect(
                                color = SteamGreenHighlight.copy(alpha = 0.06f),
                                topLeft = Offset(startX.coerceAtLeast(0f), 0f),
                                size = Size(width, effectiveHeight)
                            )
                        }
                    }

                    // MSRP Baseline (Dashed Line)
                    val msrpY = priceToY(msrp)
                    drawLine(
                        color = SteamTextDim.copy(alpha = 0.7f),
                        start = Offset(0f, msrpY),
                        end = Offset(chartWidth, msrpY),
                        strokeWidth = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )

                    // All-Time Low Baseline (Dashed Green)
                    val lowY = priceToY(lowestRecorded)
                    drawLine(
                        color = SteamGreenHighlight.copy(alpha = 0.8f),
                        start = Offset(0f, lowY),
                        end = Offset(chartWidth, lowY),
                        strokeWidth = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )

                    // Build Smooth Cubic Curve (Recharts / D3 curveMonotoneX representation)
                    val curvePath = Path()
                    val areaPath = Path()
                    val points = mutableListOf<Offset>()

                    displayPrices.forEachIndexed { index, price ->
                        val x = index * stepX
                        val y = priceToY(price)
                        points.add(Offset(x, y))

                        if (index == 0) {
                            curvePath.moveTo(x, y)
                            areaPath.moveTo(x, effectiveHeight)
                            areaPath.lineTo(x, y)
                        } else {
                            val prev = points[index - 1]
                            val midX = (prev.x + x) / 2f
                            curvePath.cubicTo(midX, prev.y, midX, y, x, y)
                            areaPath.cubicTo(midX, prev.y, midX, y, x, y)
                        }
                    }
                    areaPath.lineTo(chartWidth, effectiveHeight)
                    areaPath.close()

                    // Draw Area Gradient Under Curve (Steam Blue gradient)
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                SteamBlueLight.copy(alpha = 0.28f),
                                SteamBlueLight.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = effectiveHeight
                        )
                    )

                    // Draw Line Curve
                    drawPath(
                        path = curvePath,
                        color = SteamBlueLight,
                        style = Stroke(width = 2.5.dp.toPx())
                    )

                    // Draw Month Points
                    points.forEachIndexed { idx, pt ->
                        val isScrubbed = scrubbedIndex == idx
                        val isLowPoint = displayPrices[idx] <= lowestRecorded * 1.02
                        val pointColor = when {
                            isScrubbed -> Color.White
                            isLowPoint -> SteamGreenHighlight
                            else -> SteamBlueLight
                        }

                        // Outer ring
                        drawCircle(
                            color = SteamDarkBg,
                            radius = if (isScrubbed) 6.dp.toPx() else 4.dp.toPx(),
                            center = pt
                        )
                        // Inner dot
                        drawCircle(
                            color = pointColor,
                            radius = if (isScrubbed) 4.5.dp.toPx() else 2.5.dp.toPx(),
                            center = pt
                        )
                    }

                    // Scrubbing Vertical Guide Line (D3/Recharts cursor)
                    scrubbedIndex?.let { idx ->
                        if (idx in points.indices) {
                            val pt = points[idx]
                            drawLine(
                                color = SteamTextWhite.copy(alpha = 0.7f),
                                start = Offset(pt.x, 0f),
                                end = Offset(pt.x, effectiveHeight),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                            )
                            // Outer pulsating touch ring
                            drawCircle(
                                color = SteamBlueLight.copy(alpha = 0.4f),
                                radius = 9.dp.toPx(),
                                center = pt
                            )
                        }
                    }
                }

                // Interactive Scrubbing Tooltip Box (D3 / Recharts Popover)
                scrubbedIndex?.let { idx ->
                    if (idx in displayPrices.indices) {
                        val priceAtPoint = displayPrices[idx]
                        val monthAtPoint = displayMonths[idx]
                        val globalIdx = allMonths.indexOf(monthAtPoint)
                        val saleName = seasonalEvents[globalIdx]
                        val discountAtPoint = (((msrp - priceAtPoint) / msrp) * 100).roundToInt().coerceAtLeast(0)

                        // Position tooltip avoiding clipping on left/right borders
                        val tooltipXFraction = idx.toFloat() / (displayPrices.size - 1).coerceAtLeast(1)
                        val alignment = when {
                            tooltipXFraction > 0.7f -> Alignment.TopEnd
                            tooltipXFraction < 0.3f -> Alignment.TopStart
                            else -> Alignment.TopCenter
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = alignment
                        ) {
                            Surface(
                                color = SteamSurface.copy(alpha = 0.95f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, SteamBlueLight),
                                shadowElevation = 4.dp,
                                modifier = Modifier.testTag("price_graph_tooltip")
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = monthAtPoint.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SteamTextWhite
                                        )
                                        if (saleName != null) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "• $saleName",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = SteamGreenHighlight
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = Currencies.format(priceAtPoint, currency),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            color = if (discountAtPoint > 0) SteamGreenHighlight else SteamTextWhite
                                        )
                                        if (discountAtPoint > 0) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                color = SteamGreenDiscount,
                                                shape = RoundedCornerShape(3.dp)
                                            ) {
                                                Text(
                                                    text = "-$discountAtPoint%",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Black
                                                    ),
                                                    color = SteamGreenHighlight,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Month Labels Along X-Axis
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    displayMonths.forEachIndexed { index, m ->
                        val globalIdx = allMonths.indexOf(m)
                        val isSaleMonth = seasonalEvents.containsKey(globalIdx)
                        Text(
                            text = m,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = if (isSaleMonth) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSaleMonth) SteamGreenHighlight else SteamTextDim
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Chart Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Legend 1: Curve Price
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(SteamBlueLight, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Store Price History", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = SteamTextMuted)
                }

                // Legend 2: All-Time Low
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(SteamGreenHighlight, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("All-Time Low", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = SteamTextMuted)
                }

                // Legend 3: MSRP Retail
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(SteamTextDim, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Base MSRP", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = SteamTextMuted)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "💡 Drag or tap along the chart curve to inspect exact historical sale discounts & seasonality events.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                color = SteamTextDim
            )
        }
    }
}

/**
 * Multi-Game Historical Price Trend Comparator
 * Allows selecting multiple games to compare their price cycles side-by-side or switch between them.
 */
@Composable
fun MultiGamePriceTrendSection(
    games: List<GameItem>,
    currency: Currency = Currencies.USD,
    modifier: Modifier = Modifier
) {
    var selectedGameId by remember(games) { mutableStateOf(games.firstOrNull()?.id ?: "") }
    val selectedGame = games.find { it.id == selectedGameId } ?: games.firstOrNull()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "PRICE HISTORY & SEASONALITY COMPARISON",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SteamTextWhite
        )
        Text(
            text = "Select any game below to view historical sale cycles, price dips, and seasonal promotions.",
            style = MaterialTheme.typography.bodySmall,
            color = SteamTextMuted
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal game selector chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(games, key = { it.id }) { game ->
                val isSelected = game.id == selectedGameId
                Surface(
                    onClick = { selectedGameId = game.id },
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSelected) SteamSurfaceLight else SteamHeaderBg,
                    border = BorderStroke(1.dp, if (isSelected) SteamBlueLight else SteamBorder),
                    modifier = Modifier.testTag("trend_game_chip_${game.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSelected) SteamTextWhite else SteamTextMuted
                        )
                        if (game.discountPercent > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = SteamGreenDiscount,
                                shape = RoundedCornerShape(3.dp)
                            ) {
                                Text(
                                    text = "-${game.discountPercent}%",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = SteamGreenHighlight,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedGame != null) {
            PriceTrendGraph(
                game = selectedGame,
                currency = currency
            )
        }
    }
}
