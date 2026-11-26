package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.BudgetEngine
import com.example.model.MonthHistoryPoint
import com.example.model.RoomCategory
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Rose400
import com.example.ui.theme.Rose500
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import kotlin.math.max

fun RoomCategory.icon(): ImageVector = when (this) {
    RoomCategory.KITCHEN -> Icons.Rounded.Restaurant
    RoomCategory.LIVING_ROOM -> Icons.Rounded.Weekend
    RoomCategory.GARAGE -> Icons.Rounded.DirectionsCar
    RoomCategory.STUDY -> Icons.Rounded.School
    RoomCategory.VAULT -> Icons.Rounded.Savings
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = Slate700.copy(alpha = 0.55f),
    containerColor: Color = Slate900.copy(alpha = 0.88f),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val cardModifier = modifier
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    containerColor,
                    Slate850.copy(alpha = 0.92f)
                )
            )
        )
        .border(1.dp, borderColor, shape)
        .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m }

    Column(
        modifier = cardModifier.padding(16.dp),
        content = content
    )
}

@Composable
fun CompactFinTechTopBar(
    currentMonth: Int,
    availableBalance: Double,
    healthScore: Int,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val healthColor = when {
        healthScore >= 75 -> Emerald400
        healthScore >= 50 -> Amber400
        else -> Rose400
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Slate950.copy(alpha = 0.96f),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand + Month Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Emerald500.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = stringResource(R.string.month_label, currentMonth),
                            style = MaterialTheme.typography.labelLarge,
                            color = Emerald400,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${stringResource(R.string.available_balance_label)}: ${BudgetEngine.formatCurrency(availableBalance)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Emerald400,
                            maxLines = 1
                        )
                    }
                }

                // Health Score Badge + Reset Icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = healthColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, healthColor.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = stringResource(R.string.health_score_label),
                                tint = healthColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "$healthScore%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = healthColor
                            )
                        }
                    }

                    IconButton(
                        onClick = onResetClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reset_demo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = stringResource(R.string.reset_demo_cd),
                            tint = Slate400
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ForecastAreaChart(
    points: List<MonthHistoryPoint>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return
    var selectedIdx by remember(points) { mutableIntStateOf(points.lastIndex) }
    val selected = points.getOrElse(selectedIdx) { points.last() }

    val maxVal = remember(points) {
        max(
            1000.0,
            points.maxOf { maxOf(it.income, it.expenses, it.cumulativeSavings) } * 1.1
        )
    }

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.forecast_chart_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.forecast_chart_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = Slate400
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Legend Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ChartLegendItem(stringResource(R.string.legend_savings), Cyan400)
            ChartLegendItem(stringResource(R.string.legend_income), Emerald400)
            ChartLegendItem(stringResource(R.string.legend_expenses), Rose400)
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Multi-series Area Chart Canvas
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            val w = size.width
            val h = size.height
            val horizontalPad = 16f
            val verticalPad = 16f
            val chartW = (w - horizontalPad * 2).coerceAtLeast(1f)
            val chartH = (h - verticalPad * 2).coerceAtLeast(1f)
            val count = points.size

            // Grid lines
            for (g in 0..3) {
                val y = verticalPad + (chartH / 3f) * g
                drawLine(
                    color = Slate700.copy(alpha = 0.45f),
                    start = Offset(horizontalPad, y),
                    end = Offset(w - horizontalPad, y),
                    strokeWidth = 1.5f
                )
            }

            fun xFor(index: Int): Float {
                return if (count <= 1) w / 2f
                else horizontalPad + (chartW * index / (count - 1).toFloat())
            }

            fun yFor(value: Double): Float {
                val ratio = (value / maxVal).toFloat().coerceIn(0f, 1f)
                return verticalPad + chartH * (1f - ratio)
            }

            fun drawSeries(values: List<Double>, lineColor: Color) {
                val linePath = Path()
                val fillPath = Path()
                values.forEachIndexed { idx, v ->
                    val x = xFor(idx)
                    val y = yFor(v)
                    if (idx == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, verticalPad + chartH)
                        fillPath.lineTo(x, y)
                    } else {
                        val prevX = xFor(idx - 1)
                        val prevY = yFor(values[idx - 1])
                        val midX = (prevX + x) / 2f
                        linePath.cubicTo(midX, prevY, midX, y, x, y)
                        fillPath.cubicTo(midX, prevY, midX, y, x, y)
                    }
                    if (idx == values.lastIndex) {
                        fillPath.lineTo(x, verticalPad + chartH)
                        fillPath.close()
                    }
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.28f),
                            lineColor.copy(alpha = 0.02f)
                        ),
                        startY = verticalPad,
                        endY = verticalPad + chartH
                    )
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(
                        width = 5f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            drawSeries(points.map { it.cumulativeSavings }, Cyan400)
            drawSeries(points.map { it.income }, Emerald400)
            drawSeries(points.map { it.expenses }, Rose400)

            // Selected marker line & dots
            val selX = xFor(selectedIdx)
            drawLine(
                color = Color.White.copy(alpha = 0.35f),
                start = Offset(selX, verticalPad),
                end = Offset(selX, verticalPad + chartH),
                strokeWidth = 2f
            )
            listOf(
                selected.cumulativeSavings to Cyan400,
                selected.income to Emerald400,
                selected.expenses to Rose400
            ).forEach { (value, color) ->
                val cy = yFor(value)
                drawCircle(color = Slate950, radius = 11f, center = Offset(selX, cy))
                drawCircle(color = color, radius = 7f, center = Offset(selX, cy))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Month Selector Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIdx
                Surface(
                    color = if (isSelected) Emerald500.copy(alpha = 0.2f) else Slate800,
                    shape = RoundedCornerShape(10.dp),
                    border = if (isSelected) BorderStroke(1.dp, Emerald400) else null,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedIdx = idx }
                ) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) Emerald400 else Slate400,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Selected Month Breakdown Pill
        Surface(
            color = Slate800.copy(alpha = 0.75f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricMiniColumn("الدخل", BudgetEngine.formatCurrency(selected.income), Emerald400)
                MetricMiniColumn("المصروفات", BudgetEngine.formatCurrency(selected.expenses), Rose400)
                MetricMiniColumn("المدخرات", BudgetEngine.formatCurrency(selected.cumulativeSavings), Cyan400)
            }
        }
    }
}

@Composable
private fun ChartLegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Slate400
        )
    }
}

@Composable
private fun MetricMiniColumn(title: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = Slate400)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
