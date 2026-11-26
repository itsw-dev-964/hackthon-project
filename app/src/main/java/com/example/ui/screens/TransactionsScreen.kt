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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.BudgetEngine
import com.example.model.SavingsGoal
import com.example.model.SimulationState
import com.example.model.Transaction
import com.example.model.TransactionType
import com.example.ui.components.GlassCard
import com.example.ui.components.icon
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Rose400
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate950
import kotlin.math.roundToInt

private enum class TxFilter { ALL, EXPENSES, INCOME }

@Composable
fun TransactionsScreen(
    state: SimulationState,
    onDeleteTransaction: (String) -> Unit,
    onContributeGoal: (String) -> Unit,
    onOpenAddGoal: () -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(TxFilter.ALL) }
    val monthTransactions = remember(state.transactions, state.currentMonth, filter) {
        state.transactions
            .filter { it.month == state.currentMonth }
            .filter {
                when (filter) {
                    TxFilter.ALL -> true
                    TxFilter.EXPENSES -> it.type == TransactionType.EXPENSE
                    TxFilter.INCOME -> it.type == TransactionType.INCOME
                }
            }
    }

    val incomeTotal = BudgetEngine.calculateMonthlyIncome(state)
    val expenseTotal = BudgetEngine.calculateMonthlyExpenses(state, includeVaultTransfers = true)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Monthly Summary Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    borderColor = Emerald500.copy(alpha = 0.35f)
                ) {
                    Text("إجمالي الدخل", style = MaterialTheme.typography.labelMedium, color = Slate400)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = BudgetEngine.formatCurrency(incomeTotal),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Emerald400
                    )
                }
                GlassCard(
                    modifier = Modifier.weight(1f),
                    borderColor = Rose400.copy(alpha = 0.35f)
                ) {
                    Text("إجمالي الصرف", style = MaterialTheme.typography.labelMedium, color = Slate400)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = BudgetEngine.formatCurrency(expenseTotal),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Rose400
                    )
                }
            }
        }

        // Savings Goals Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.savings_goals_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onOpenAddGoal,
                    modifier = Modifier.testTag("add_goal_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.add_goal_btn))
                }
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.savingsGoals, key = { it.id }) { goal ->
                    SavingsGoalCard(
                        goal = goal,
                        onContribute = { onContributeGoal(goal.id) }
                    )
                }
            }
        }

        // Transactions Header + Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.transactions_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filter == TxFilter.ALL,
                        onClick = { filter = TxFilter.ALL },
                        label = { Text(stringResource(R.string.filter_all)) }
                    )
                    FilterChip(
                        selected = filter == TxFilter.EXPENSES,
                        onClick = { filter = TxFilter.EXPENSES },
                        label = { Text(stringResource(R.string.filter_expenses)) }
                    )
                    FilterChip(
                        selected = filter == TxFilter.INCOME,
                        onClick = { filter = TxFilter.INCOME },
                        label = { Text(stringResource(R.string.filter_income)) }
                    )
                }
            }
        }

        if (monthTransactions.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "لا توجد معاملات مطابقة لهذا التصنيف في هذا الشهر.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400
                    )
                }
            }
        } else {
            items(monthTransactions, key = { it.id }) { tx ->
                TransactionRowCard(
                    transaction = tx,
                    onDelete = { onDeleteTransaction(tx.id) }
                )
            }
        }
    }
}

@Composable
private fun SavingsGoalCard(
    goal: SavingsGoal,
    onContribute: () -> Unit
) {
    val progress = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 1f
    val pct = (progress * 100).roundToInt()
    val iconVector = when (goal.iconKey) {
        "shield" -> Icons.Rounded.Security
        "flight" -> Icons.Rounded.FlightTakeoff
        else -> Icons.Rounded.Star
    }

    GlassCard(
        modifier = Modifier.width(260.dp),
        borderColor = Cyan400.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Cyan400.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = goal.title,
                    tint = Cyan400,
                    modifier = Modifier
                        .padding(7.dp)
                        .size(20.dp)
                )
            }
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Emerald400
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = goal.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${BudgetEngine.formatCurrency(goal.currentAmount)} / ${BudgetEngine.formatCurrency(goal.targetAmount)}",
            style = MaterialTheme.typography.bodySmall,
            color = Slate400
        )

        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = Emerald400,
            trackColor = Slate800,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50))
        )

        Spacer(modifier = Modifier.height(10.dp))
        FilledTonalButton(
            onClick = onContribute,
            enabled = goal.currentAmount < goal.targetAmount,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = Emerald500.copy(alpha = 0.18f),
                contentColor = Emerald400
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .testTag("contribute_goal_${goal.id}")
        ) {
            Text(
                text = if (goal.currentAmount >= goal.targetAmount) "مكتمل!" else stringResource(R.string.contribute_goal_btn),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TransactionRowCard(
    transaction: Transaction,
    onDelete: () -> Unit
) {
    val isIncome = transaction.type == TransactionType.INCOME
    val amountColor = if (isIncome) Emerald400 else Rose400
    val prefix = if (isIncome) "+" else "-"

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = Slate800
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = amountColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = transaction.room?.icon()
                            ?: if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                        contentDescription = null,
                        tint = amountColor,
                        modifier = Modifier
                            .padding(9.dp)
                            .size(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = transaction.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = transaction.room?.titleAr ?: "دخل الأسرة",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate400
                        )
                        if (transaction.isRecurring) {
                            Surface(
                                color = Slate800,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, Slate800)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Repeat,
                                        contentDescription = null,
                                        tint = Cyan400,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = "شهري",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Cyan400
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$prefix${BudgetEngine.formatCurrency(transaction.amount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.delete_cd),
                        tint = Slate400,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
