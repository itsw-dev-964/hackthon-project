package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.BudgetEngine
import com.example.model.DecisionComparison
import com.example.model.DecisionOption
import com.example.model.RiskLevel
import com.example.model.SimulationState
import com.example.ui.components.GlassCard
import com.example.ui.theme.Amber400
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Rose400
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate950

private val presetDilemmas = listOf(
    "شراء سيارة بالتقسيط مقابل المواصلات",
    "شراء جهاز جديد نقداً مقابل التقسيط",
    "الانتقال لمنزل أكبر مقابل الادخار",
    "سفر عائلي في الإجازة أم سداد مبكر"
)

@Composable
fun ComparatorScreen(
    state: SimulationState,
    isEvaluating: Boolean,
    errorMessage: String?,
    hasFallback: Boolean,
    onEvaluate: (String) -> Unit,
    onUseFallback: () -> Unit,
    onAdoptOption: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var dilemmaInput by remember { mutableStateOf(presetDilemmas.first()) }
    val comparison = state.recentComparison

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.comparator_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.comparator_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400
                )
            }
        }

        // Input Card + Presets
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = Cyan400.copy(alpha = 0.35f)
            ) {
                OutlinedTextField(
                    value = dilemmaInput,
                    onValueChange = { dilemmaInput = it },
                    label = { Text(stringResource(R.string.dilemma_hint)) },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dilemma_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presetDilemmas) { preset ->
                        SuggestionChip(
                            onClick = { dilemmaInput = preset },
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { onEvaluate(dilemmaInput) },
                    enabled = !isEvaluating && dilemmaInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald500,
                        contentColor = Slate950
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("evaluate_decision_button")
                ) {
                    if (isEvaluating) {
                        CircularProgressIndicator(
                            color = Slate950,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("جاري التحليل بميزانيتك الفعلية...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.analyze_decision_btn),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Transparent AI Error Banner + Optional Local Fallback Button
        if (!errorMessage.isNullOrBlank()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = Amber400.copy(alpha = 0.55f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = Amber400
                        )
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Amber400
                        )
                    }
                    if (hasFallback) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onUseFallback,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("عرض مقارنة تقديرية محلية")
                        }
                    }
                }
            }
        }

        // Comparison Result Cards
        if (comparison != null) {
            item {
                ComparisonResultSection(
                    comparison = comparison,
                    onAdoptOption = onAdoptOption
                )
            }
        }

        // Applied Decisions Log
        if (state.appliedDecisions.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "القرارات المعتمدة سابقاً",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    state.appliedDecisions.forEach { itemText ->
                        Text(
                            text = "• $itemText",
                            style = MaterialTheme.typography.bodySmall,
                            color = Emerald400
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonResultSection(
    comparison: DecisionComparison,
    onAdoptOption: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // AI Final Verdict
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = Emerald500.copy(alpha = 0.45f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Emerald400,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.ai_verdict_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Emerald400
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = comparison.verdict,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        DecisionOptionCard(
            badgeLabel = stringResource(R.string.option_a_badge),
            option = comparison.optionA,
            isRecommended = comparison.recommendedOption == "A",
            adoptButtonText = stringResource(R.string.adopt_option_a),
            onAdopt = { onAdoptOption(true) }
        )

        DecisionOptionCard(
            badgeLabel = stringResource(R.string.option_b_badge),
            option = comparison.optionB,
            isRecommended = comparison.recommendedOption == "B",
            adoptButtonText = stringResource(R.string.adopt_option_b),
            onAdopt = { onAdoptOption(false) }
        )
    }
}

@Composable
private fun DecisionOptionCard(
    badgeLabel: String,
    option: DecisionOption,
    isRecommended: Boolean,
    adoptButtonText: String,
    onAdopt: () -> Unit
) {
    val riskColor = when (option.riskLevel) {
        RiskLevel.LOW -> Emerald400
        RiskLevel.MEDIUM -> Amber400
        RiskLevel.HIGH -> Rose400
    }
    val borderColor = if (isRecommended) Emerald400.copy(alpha = 0.7f) else Slate700

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = borderColor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = Cyan400.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Cyan400,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (isRecommended) {
                    Surface(
                        color = Emerald500.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "موصى به",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald400,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Surface(
                color = riskColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, riskColor.copy(alpha = 0.4f))
            ) {
                Text(
                    text = option.riskLevel.labelAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = riskColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = option.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            color = Slate800.copy(alpha = 0.75f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.monthly_impact_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate400
                    )
                    Text(
                        text = BudgetEngine.formatCurrency(option.monthlyImpact),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Rose400
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.savings_delay_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate400
                    )
                    Text(
                        text = "${option.savingsDelayMonths} أشهر",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Amber400
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        option.pros.forEach { pro ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Emerald400,
                    modifier = Modifier.size(15.dp)
                )
                Text(text = pro, style = MaterialTheme.typography.bodySmall)
            }
        }
        option.cons.forEach { con ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.RemoveCircleOutline,
                    contentDescription = null,
                    tint = Rose400,
                    modifier = Modifier.size(15.dp)
                )
                Text(text = con, style = MaterialTheme.typography.bodySmall, color = Slate400)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Slate800)
        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onAdopt,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRecommended) Emerald500 else Slate800,
                contentColor = if (isRecommended) Slate950 else MaterialTheme.colorScheme.onSurface
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            Text(text = adoptButtonText, fontWeight = FontWeight.Bold)
        }
    }
}
