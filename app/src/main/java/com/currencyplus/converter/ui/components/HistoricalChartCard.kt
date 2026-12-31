package com.currencyplus.converter.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.currencyplus.converter.R
import com.currencyplus.converter.data.model.AppLanguage
import com.currencyplus.converter.data.model.ChartPeriod
import com.currencyplus.converter.data.model.ChartStatistics
import com.currencyplus.converter.data.model.HistoricalPoint
import com.currencyplus.converter.data.model.HistoricalSeries
import com.currencyplus.converter.domain.CurrencyCalculator
import com.currencyplus.converter.ui.theme.CurrencyPlusThemeDefaults
import java.math.BigDecimal
import java.util.Locale

@Composable
fun HistoricalChartCard(
    series: HistoricalSeries?,
    stats: ChartStatistics?,
    selectedPeriod: ChartPeriod,
    precision: Int,
    language: AppLanguage,
    isLoading: Boolean,
    onPeriodSelected: (ChartPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CurrencyPlusThemeDefaults.colors
    val locale = if (language == AppLanguage.ARABIC) Locale("ar") else Locale.ENGLISH
    var selectedIndex by remember(series) { mutableStateOf<Int?>(null) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.cardBackground,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.chart_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isLoading) {
                    CircularProgressIndicator(
                        color = colors.accentGold,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Period Selector Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.6f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ChartPeriod.entries.forEach { period ->
                    val isSelected = period == selectedPeriod
                    val labelRes = when (period) {
                        ChartPeriod.WEEK -> R.string.period_7d
                        ChartPeriod.MONTH -> R.string.period_1m
                        ChartPeriod.THREE_MONTHS -> R.string.period_3m
                        ChartPeriod.YEAR -> R.string.period_1y
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isSelected) colors.accentGold else Color.Transparent)
                            .clickable { onPeriodSelected(period) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else colors.mutedText,
                            maxLines = 1
                        )
                    }
                }
            }

            val points = series?.points.orEmpty()
            if (points.size >= 2) {
                val activePoint = selectedIndex?.let { points.getOrNull(it) }
                if (activePoint != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.accentGoldSoft)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = CurrencyCalculator.formatShortDate(activePoint.timestampMillis, locale),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = CurrencyCalculator.formatDecimal(activePoint.rate, precision),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.accentGold
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.chart_touch_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.mutedText
                    )
                }

                InteractiveLineChart(
                    points = points,
                    precision = precision,
                    locale = locale,
                    selectedIndex = selectedIndex,
                    onSelectIndex = { selectedIndex = it }
                )

                Text(
                    text = stringResource(R.string.market_closed_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedText
                )
            } else {
                // Honest empty state — zero fake/artificial market data
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(0.8.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShowChart,
                        contentDescription = null,
                        tint = colors.accentGold.copy(alpha = 0.7f),
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.chart_no_data),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.chart_no_data_sub),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.mutedText,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Summary Stats Row: High / Low / Average / Change %
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip(
                    label = stringResource(R.string.stat_high),
                    value = stats?.let { CurrencyCalculator.formatDecimal(it.high, precision) } ?: "—",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    label = stringResource(R.string.stat_low),
                    value = stats?.let { CurrencyCalculator.formatDecimal(it.low, precision) } ?: "—",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip(
                    label = stringResource(R.string.stat_average),
                    value = stats?.let { CurrencyCalculator.formatDecimal(it.average, precision) } ?: "—",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                val changeColor = when {
                    stats == null -> colors.mutedText
                    stats.changePercent > BigDecimal.ZERO -> colors.positive
                    stats.changePercent < BigDecimal.ZERO -> colors.negative
                    else -> MaterialTheme.colorScheme.onSurface
                }
                StatChip(
                    label = stringResource(R.string.stat_change),
                    value = stats?.let { CurrencyCalculator.formatPercent(it.changePercent) } ?: "—",
                    valueColor = changeColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun InteractiveLineChart(
    points: List<HistoricalPoint>,
    precision: Int,
    locale: Locale,
    selectedIndex: Int?,
    onSelectIndex: (Int?) -> Unit
) {
    val colors = CurrencyPlusThemeDefaults.colors
    val minRate = points.minOf { it.rate.toDouble() }
    val maxRate = points.maxOf { it.rate.toDouble() }
    val span = (maxRate - minRate).takeIf { it > 0.0 } ?: 1.0

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vertical Y-axis labels
            Column(
                modifier = Modifier
                    .height(160.dp)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = CurrencyCalculator.formatDecimal(BigDecimal.valueOf(maxRate), precision.coerceAtMost(4)),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedText
                )
                Text(
                    text = CurrencyCalculator.formatDecimal(
                        BigDecimal.valueOf((maxRate + minRate) / 2.0),
                        precision.coerceAtMost(4)
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedText
                )
                Text(
                    text = CurrencyCalculator.formatDecimal(BigDecimal.valueOf(minRate), precision.coerceAtMost(4)),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedText
                )
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(160.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            val idx = ((offset.x / size.width.toFloat()) * (points.size - 1))
                                .toInt()
                                .coerceIn(0, points.lastIndex)
                            onSelectIndex(idx)
                        }
                    }
                    .pointerInput(points) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { change, _ ->
                                val idx = ((change.position.x / size.width.toFloat()) * (points.size - 1))
                                    .toInt()
                                    .coerceIn(0, points.lastIndex)
                                onSelectIndex(idx)
                            }
                        )
                    }
            ) {
                val w = size.width
                val h = size.height
                val topPad = 8.dp.toPx()
                val bottomPad = 8.dp.toPx()
                val drawH = h - topPad - bottomPad

                // Thin horizontal grid lines
                val gridLines = 3
                for (i in 0 until gridLines) {
                    val y = topPad + (drawH * i / (gridLines - 1))
                    drawLine(
                        color = colors.chartGrid,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val coords = points.mapIndexed { idx, pt ->
                    val x = w * idx.toFloat() / (points.size - 1).toFloat()
                    val normalizedY = ((pt.rate.toDouble() - minRate) / span).toFloat()
                    val y = topPad + drawH * (1f - normalizedY)
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    coords.forEachIndexed { idx, offset ->
                        if (idx == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, h)
                    lineTo(coords.first().x, h)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(colors.chartFillTop, Color.Transparent),
                        startY = topPad,
                        endY = h
                    )
                )

                drawPath(
                    path = linePath,
                    color = colors.chartLine,
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                if (selectedIndex != null && selectedIndex in coords.indices) {
                    val pt = coords[selectedIndex]
                    drawLine(
                        color = colors.accentGold.copy(alpha = 0.5f),
                        start = Offset(pt.x, topPad),
                        end = Offset(pt.x, h),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawCircle(
                        color = colors.cardBackground,
                        radius = 6.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = colors.accentGold,
                        radius = 4.dp.toPx(),
                        center = pt
                    )
                }
            }
        }

        // Horizontal X-axis date labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 52.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val midIndex = points.size / 2
            Text(
                text = CurrencyCalculator.formatShortDate(points.first().timestampMillis, locale),
                style = MaterialTheme.typography.labelMedium,
                color = colors.mutedText
            )
            Text(
                text = CurrencyCalculator.formatShortDate(points[midIndex].timestampMillis, locale),
                style = MaterialTheme.typography.labelMedium,
                color = colors.mutedText
            )
            Text(
                text = CurrencyCalculator.formatShortDate(points.last().timestampMillis, locale),
                style = MaterialTheme.typography.labelMedium,
                color = colors.mutedText
            )
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = CurrencyPlusThemeDefaults.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.5f))
            .border(0.6.dp, colors.cardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.mutedText,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor,
            maxLines = 1
        )
    }
}
