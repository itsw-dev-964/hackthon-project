package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.BudgetEngine
import com.example.model.BudgetAlert
import com.example.model.CapStatus
import com.example.model.SimulationState
import com.example.ui.components.ForecastAreaChart
import com.example.ui.components.GlassCard
import com.example.ui.theme.Amber400
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Rose400
import com.example.ui.theme.Slate400

@Composable
fun ForecastsScreen(
    state: SimulationState,
    modifier: Modifier = Modifier
) {
    val alerts = remember(state) { BudgetEngine.generateOverrunAlerts(state) }
    val forecastPoints = remember(state) { BudgetEngine.generateSixMonthForecast(state) }
    val projected6MonthSavings = forecastPoints.lastOrNull()?.cumulativeSavings ?: 0.0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Smart Alert Center Header
        item {
            Text(
                text = stringResource(R.string.alert_center_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (alerts.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = Emerald400.copy(alpha = 0.45f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Emerald400
                        )
                        Text(
                            text = stringResource(R.string.all_clear_alert),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Emerald400
                        )
                    }
                }
            }
        } else {
            items(alerts, key = { it.id }) { alert ->
                AlertCard(alert)
            }
        }

        // 6-Month Area Chart
        item {
            ForecastAreaChart(points = forecastPoints)
        }

        // 6-Month Savings Projection Highlight
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = Cyan400.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "صافي المدخرات المتوقعة بعد 6 أشهر",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "بناءً على التزاماتك المتكررة ونمط الصرف الحالي",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400
                        )
                    }
                    Text(
                        text = BudgetEngine.formatCurrency(projected6MonthSavings),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Cyan400
                    )
                }
            }
        }
    }
}

@Composable
private fun AlertCard(alert: BudgetAlert) {
    val isExceeded = alert.severity == CapStatus.EXCEEDED
    val color = if (isExceeded) Rose400 else Amber400
    val icon = if (isExceeded) Icons.Rounded.ErrorOutline else Icons.Rounded.WarningAmber

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = color.copy(alpha = 0.5f)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = color.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = alert.title,
                    tint = color,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text = alert.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
