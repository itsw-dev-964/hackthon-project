package com.example.engine

import com.example.model.BudgetAlert
import com.example.model.CapStatus
import com.example.model.ChallengeChoice
import com.example.model.DecisionComparison
import com.example.model.HouseholdChallenge
import com.example.model.MonthHistoryPoint
import com.example.model.RoomCategory
import com.example.model.SavingsGoal
import com.example.model.SimulationState
import com.example.model.SpendingCap
import com.example.model.Transaction
import com.example.model.TransactionType
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object BudgetEngine {

    fun formatCurrency(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 0
        }
        return "${formatter.format(amount.roundToInt())} ر.س"
    }

    fun createInitialDemoState(): SimulationState {
        val initialCaps = listOf(
            SpendingCap(RoomCategory.KITCHEN, 3200.0),
            SpendingCap(RoomCategory.LIVING_ROOM, 2800.0),
            SpendingCap(RoomCategory.GARAGE, 1600.0),
            SpendingCap(RoomCategory.STUDY, 2000.0),
            SpendingCap(RoomCategory.VAULT, 3500.0)
        )

        val initialGoals = listOf(
            SavingsGoal(
                id = "goal_emergency",
                title = "صندوق الطوارئ العائلي",
                targetAmount = 25000.0,
                currentAmount = 12500.0,
                monthlyContribution = 1500.0,
                iconKey = "shield"
            ),
            SavingsGoal(
                id = "goal_vacation",
                title = "رحلة العائلة الصيفية",
                targetAmount = 10000.0,
                currentAmount = 4500.0,
                monthlyContribution = 1000.0,
                iconKey = "flight"
            )
        )

        val history = listOf(
            MonthHistoryPoint(1, "الشهر 1", 14500.0, 10800.0, 11200.0, 78),
            MonthHistoryPoint(2, "الشهر 2", 14500.0, 11400.0, 14300.0, 74),
            MonthHistoryPoint(3, "الشهر 3", 15200.0, 10900.0, 17000.0, 81)
        )

        val month4Transactions = listOf(
            Transaction(
                id = "tx_salary_4",
                title = "الراتب الشهري للأسرة",
                amount = 14500.0,
                type = TransactionType.INCOME,
                room = null,
                month = 4,
                isRecurring = true
            ),
            Transaction(
                id = "tx_side_4",
                title = "دخل استشاري إضافي",
                amount = 1200.0,
                type = TransactionType.INCOME,
                room = null,
                month = 4,
                isRecurring = false
            ),
            Transaction(
                id = "tx_k_1",
                title = "مقاضي السوبرماركت الأسبوعية",
                amount = 1850.0,
                type = TransactionType.EXPENSE,
                room = RoomCategory.KITCHEN,
                month = 4,
                isRecurring = true
            ),
            Transaction(
                id = "tx_k_2",
                title = "خضروات ولحوم طازجة",
                amount = 930.0,
                type = TransactionType.EXPENSE,
                room = RoomCategory.KITCHEN,
                month = 4,
                isRecurring = false
            ),
            Transaction(
                id = "tx_l_1",
                title = "فاتورة الكهرباء والإنترنت",
                amount = 1350.0,
                type = TransactionType.EXPENSE,
                room = RoomCategory.LIVING_ROOM,
                month = 4,
                isRecurring = true
            ),
            Transaction(
                id = "tx_l_2",
                title = "نزهة عائلية وعطلة نهاية الأسبوع",
                amount = 750.0,
                type = TransactionType.EXPENSE,
                room = RoomCategory.LIVING_ROOM,
                month = 4,
                isRecurring = false
            ),
            Transaction(
                id = "tx_g_1",
                title = "وقود السيارات وتنقلات",
                amount = 920.0,
                type = TransactionType.EXPENSE,
                room = RoomCategory.GARAGE,
                month = 4,
                isRecurring = true
            ),
            Transaction(
                id = "tx_g_2",
                title = "صيانة إطارات وخدمة السيارة",
                amount = 900.0,
                type = TransactionType.EXPENSE,
                room = RoomCategory.GARAGE,
                month = 4,
                isRecurring = false
            ),
            Transaction(
                id = "tx_s_1",
                title = "مستلزمات دراسية وتأمين صحي",
                amount = 1150.0,
                type = TransactionType.EXPENSE,
                room = RoomCategory.STUDY,
                month = 4,
                isRecurring = true
            ),
            Transaction(
                id = "tx_v_1",
                title = "تحويل تلقائي لأهداف الادخار",
                amount = 2500.0,
                type = TransactionType.EXPENSE,
                room = RoomCategory.VAULT,
                month = 4,
                isRecurring = true
            )
        )

        return SimulationState(
            currentMonth = 4,
            availableBalance = 18400.0,
            monthlySalary = 14500.0,
            transactions = month4Transactions,
            spendingCaps = initialCaps,
            savingsGoals = initialGoals,
            history = history,
            lastInsight = "تنبيه ذكي: مصاريف الكراج تجاوزت السقف بنسبة 114% بسبب صيانة السيارة، والمطبخ يقترب من الحد (87%)."
        )
    }

    fun getCapLimit(state: SimulationState, room: RoomCategory): Double {
        return state.spendingCaps.firstOrNull { it.room == room }?.limit ?: 2000.0
    }

    fun calculateRoomSpent(
        state: SimulationState,
        room: RoomCategory,
        month: Int = state.currentMonth
    ): Double {
        return state.transactions
            .filter { it.month == month && it.type == TransactionType.EXPENSE && it.room == room }
            .sumOf { it.amount }
    }

    fun calculateMonthlyIncome(
        state: SimulationState,
        month: Int = state.currentMonth
    ): Double {
        return state.transactions
            .filter { it.month == month && it.type == TransactionType.INCOME }
            .sumOf { it.amount }
    }

    fun calculateMonthlyExpenses(
        state: SimulationState,
        month: Int = state.currentMonth,
        includeVaultTransfers: Boolean = false
    ): Double {
        return state.transactions
            .filter {
                it.month == month &&
                    it.type == TransactionType.EXPENSE &&
                    (includeVaultTransfers || it.room != RoomCategory.VAULT)
            }
            .sumOf { it.amount }
    }

    fun getCapStatus(spent: Double, limit: Double): CapStatus {
        if (limit <= 0.0) return CapStatus.EXCEEDED
        val ratio = spent / limit
        return when {
            ratio >= 1.0 -> CapStatus.EXCEEDED
            ratio > 0.8 -> CapStatus.WARNING
            else -> CapStatus.SAFE
        }
    }

    fun calculateHealthScore(state: SimulationState): Int {
        val income = max(calculateMonthlyIncome(state), state.monthlySalary)
        val expenses = calculateMonthlyExpenses(state, includeVaultTransfers = false)
        val vaultSaved = calculateRoomSpent(state, RoomCategory.VAULT)

        // 1. Savings rate score (max 35 pts)
        val savingsRate = if (income > 0) (vaultSaved / income) else 0.0
        val savingsScore = min(35.0, (savingsRate / 0.25) * 35.0)

        // 2. Surplus vs deficit score (max 25 pts)
        val netFlow = income - expenses
        val cashflowScore = if (income > 0) {
            ((netFlow / income).coerceIn(-0.2, 0.4) + 0.2) / 0.6 * 25.0
        } else 10.0

        // 3. Room cap adherence score (max 25 pts)
        var capPenalties = 0.0
        RoomCategory.entries.filter { it != RoomCategory.VAULT }.forEach { room ->
            val spent = calculateRoomSpent(state, room)
            val limit = getCapLimit(state, room)
            when (getCapStatus(spent, limit)) {
                CapStatus.EXCEEDED -> capPenalties += 8.0
                CapStatus.WARNING -> capPenalties += 3.5
                CapStatus.SAFE -> Unit
            }
        }
        val capScore = max(0.0, 25.0 - capPenalties)

        // 4. Savings goals progress (max 15 pts)
        val totalTarget = state.savingsGoals.sumOf { it.targetAmount }
        val totalCurrent = state.savingsGoals.sumOf { it.currentAmount }
        val goalProgress = if (totalTarget > 0) (totalCurrent / totalTarget).coerceIn(0.0, 1.0) else 0.5
        val goalScore = goalProgress * 15.0

        return (savingsScore + cashflowScore + capScore + goalScore).roundToInt().coerceIn(0, 100)
    }

    fun generateOverrunAlerts(state: SimulationState): List<BudgetAlert> {
        val alerts = mutableListOf<BudgetAlert>()

        RoomCategory.entries.forEach { room ->
            val spent = calculateRoomSpent(state, room)
            val limit = getCapLimit(state, room)
            val status = getCapStatus(spent, limit)
            val pct = if (limit > 0) ((spent / limit) * 100).roundToInt() else 100

            if (status == CapStatus.EXCEEDED && room != RoomCategory.VAULT) {
                alerts.add(
                    BudgetAlert(
                        id = "alert_${room.name}",
                        title = "تجاوز سقف ${room.titleAr}",
                        message = "وصل الإنفاق إلى ${formatCurrency(spent)} من أصل ${formatCurrency(limit)} ($pct%). يُنصح بتقليص المصروفات فوراً.",
                        severity = CapStatus.EXCEEDED,
                        room = room
                    )
                )
            } else if (status == CapStatus.WARNING && room != RoomCategory.VAULT) {
                alerts.add(
                    BudgetAlert(
                        id = "alert_${room.name}",
                        title = "تحذير اقتراب السقف: ${room.titleAr}",
                        message = "تم استهلاك $pct% من سقف ${room.titleAr}. المتبقي ${formatCurrency(max(0.0, limit - spent))}.",
                        severity = CapStatus.WARNING,
                        room = room
                    )
                )
            }
        }

        val income = calculateMonthlyIncome(state)
        val expenses = calculateMonthlyExpenses(state, includeVaultTransfers = true)
        if (expenses > income) {
            alerts.add(
                BudgetAlert(
                    id = "alert_deficit",
                    title = "توقع عجز في نهاية الشهر",
                    message = "إجمالي الالتزامات والادخار (${formatCurrency(expenses)}) يتجاوز الدخل الشهري (${formatCurrency(income)}).",
                    severity = CapStatus.EXCEEDED,
                    room = null
                )
            )
        }

        return alerts
    }

    fun generateSixMonthForecast(state: SimulationState): List<MonthHistoryPoint> {
        val recurringIncome = state.transactions
            .filter { it.month == state.currentMonth && it.type == TransactionType.INCOME && it.isRecurring }
            .sumOf { it.amount }
            .let { if (it > 0) it else state.monthlySalary }

        val recurringExpenses = state.transactions
            .filter {
                it.month == state.currentMonth &&
                    it.type == TransactionType.EXPENSE &&
                    it.isRecurring &&
                    it.room != RoomCategory.VAULT
            }
            .sumOf { it.amount }

        val currentVariableExpenses = state.transactions
            .filter {
                it.month == state.currentMonth &&
                    it.type == TransactionType.EXPENSE &&
                    !it.isRecurring &&
                    it.room != RoomCategory.VAULT
            }
            .sumOf { it.amount }

        // Smooth baseline expenses with slight seasonal trend
        val baseMonthlyExpenses = recurringExpenses + (currentVariableExpenses * 0.65)
        var cumulativeSavings = state.savingsGoals.sumOf { it.currentAmount }
        val baseHealth = calculateHealthScore(state)

        return (1..6).map { step ->
            val futureMonth = state.currentMonth + step
            val seasonalFactor = when (step % 3) {
                0 -> 1.05
                1 -> 0.97
                else -> 1.01
            }
            val projectedExpenses = (baseMonthlyExpenses * seasonalFactor).roundToInt().toDouble()
            val projectedMonthlySavings = max(0.0, recurringIncome - projectedExpenses)
            cumulativeSavings += projectedMonthlySavings
            val projectedHealth = (baseHealth + step * 2).coerceIn(30, 98)
            MonthHistoryPoint(
                month = futureMonth,
                label = "ش $futureMonth",
                income = recurringIncome,
                expenses = projectedExpenses,
                cumulativeSavings = cumulativeSavings,
                healthScore = projectedHealth
            )
        }
    }

    fun addTransaction(
        state: SimulationState,
        title: String,
        amount: Double,
        type: TransactionType,
        room: RoomCategory?,
        isRecurring: Boolean
    ): SimulationState {
        val newTx = Transaction(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            title = title,
            amount = amount,
            type = type,
            room = if (type == TransactionType.EXPENSE) (room ?: RoomCategory.LIVING_ROOM) else null,
            month = state.currentMonth,
            isRecurring = isRecurring
        )
        val balanceDelta = if (type == TransactionType.INCOME) amount else -amount
        return state.copy(
            availableBalance = max(0.0, state.availableBalance + balanceDelta),
            transactions = listOf(newTx) + state.transactions
        )
    }

    fun deleteTransaction(state: SimulationState, transactionId: String): SimulationState {
        val target = state.transactions.firstOrNull { it.id == transactionId } ?: return state
        val balanceDelta = if (target.type == TransactionType.INCOME) -target.amount else target.amount
        return state.copy(
            availableBalance = max(0.0, state.availableBalance + balanceDelta),
            transactions = state.transactions.filterNot { it.id == transactionId }
        )
    }

    fun updateSpendingCap(state: SimulationState, room: RoomCategory, newLimit: Double): SimulationState {
        val updatedCaps = state.spendingCaps.map {
            if (it.room == room) it.copy(limit = max(200.0, newLimit)) else it
        }
        return state.copy(spendingCaps = updatedCaps)
    }

    fun contributeToGoal(state: SimulationState, goalId: String, amount: Double): SimulationState {
        if (amount <= 0.0) return state
        val targetGoal = state.savingsGoals.firstOrNull { it.id == goalId } ?: return state
        val updatedGoals = state.savingsGoals.map { goal ->
            if (goal.id == goalId) {
                goal.copy(currentAmount = min(goal.targetAmount, goal.currentAmount + amount))
            } else goal
        }
        val vaultTx = Transaction(
            id = "tx_goal_${UUID.randomUUID().toString().take(6)}",
            title = "إيداع في ${targetGoal.title}",
            amount = amount,
            type = TransactionType.EXPENSE,
            room = RoomCategory.VAULT,
            month = state.currentMonth,
            isRecurring = false
        )
        return state.copy(
            availableBalance = max(0.0, state.availableBalance - amount),
            savingsGoals = updatedGoals,
            transactions = listOf(vaultTx) + state.transactions
        )
    }

    fun addSavingsGoal(
        state: SimulationState,
        title: String,
        targetAmount: Double,
        monthlyContribution: Double
    ): SimulationState {
        val newGoal = SavingsGoal(
            id = "goal_${UUID.randomUUID().toString().take(8)}",
            title = title,
            targetAmount = max(500.0, targetAmount),
            currentAmount = 0.0,
            monthlyContribution = max(100.0, monthlyContribution),
            iconKey = "star"
        )
        return state.copy(savingsGoals = state.savingsGoals + newGoal)
    }

    fun advanceMonth(state: SimulationState): SimulationState {
        val currentIncome = calculateMonthlyIncome(state)
        val currentExpenses = calculateMonthlyExpenses(state, includeVaultTransfers = false)
        val currentHealth = calculateHealthScore(state)
        val prevCumulative = state.history.lastOrNull()?.cumulativeSavings
            ?: state.savingsGoals.sumOf { it.currentAmount }
        val netSavedThisMonth = max(0.0, currentIncome - currentExpenses)

        val closedMonthPoint = MonthHistoryPoint(
            month = state.currentMonth,
            label = "الشهر ${state.currentMonth}",
            income = currentIncome,
            expenses = currentExpenses,
            cumulativeSavings = prevCumulative + netSavedThisMonth,
            healthScore = currentHealth
        )

        val nextMonth = state.currentMonth + 1

        // Apply monthly contributions to savings goals
        val updatedGoals = state.savingsGoals.map { goal ->
            val remainingNeeded = max(0.0, goal.targetAmount - goal.currentAmount)
            val contribution = min(remainingNeeded, goal.monthlyContribution)
            goal.copy(currentAmount = goal.currentAmount + contribution)
        }

        // Carry over recurring transactions into the new month
        val recurringCopies = state.transactions
            .filter { it.month == state.currentMonth && it.isRecurring }
            .map { tx ->
                tx.copy(
                    id = "tx_${nextMonth}_${UUID.randomUUID().toString().take(6)}",
                    month = nextMonth,
                    timestamp = System.currentTimeMillis()
                )
            }

        val newIncome = recurringCopies.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val newExpenses = recurringCopies.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

        return state.copy(
            currentMonth = nextMonth,
            availableBalance = max(0.0, state.availableBalance + newIncome - newExpenses),
            transactions = recurringCopies + state.transactions,
            savingsGoals = updatedGoals,
            history = (state.history + closedMonthPoint).takeLast(12)
        )
    }

    fun applyChallengeChoice(
        state: SimulationState,
        challenge: HouseholdChallenge,
        choice: ChallengeChoice
    ): SimulationState {
        val isIncome = choice.impactType.equals("INCOME", ignoreCase = true)
        val isSavings = choice.impactType.equals("SAVINGS", ignoreCase = true)

        val txType = if (isIncome) TransactionType.INCOME else TransactionType.EXPENSE
        val room = if (isSavings) RoomCategory.VAULT else choice.targetRoom

        val newTx = Transaction(
            id = "tx_ch_${UUID.randomUUID().toString().take(6)}",
            title = "${challenge.title}: ${choice.title}",
            amount = choice.impactAmount,
            type = txType,
            room = if (txType == TransactionType.EXPENSE) room else null,
            month = state.currentMonth,
            isRecurring = false
        )

        val balanceDelta = if (isIncome) choice.impactAmount else -choice.impactAmount
        val updatedGoals = if (isSavings && state.savingsGoals.isNotEmpty()) {
            val first = state.savingsGoals.first()
            state.savingsGoals.mapIndexed { idx, g ->
                if (idx == 0) g.copy(currentAmount = min(g.targetAmount, g.currentAmount + choice.impactAmount))
                else g
            }
        } else state.savingsGoals

        return state.copy(
            availableBalance = max(0.0, state.availableBalance + balanceDelta),
            transactions = listOf(newTx) + state.transactions,
            savingsGoals = updatedGoals,
            activeChallenge = null,
            lastInsight = "تم تطبيق قرار (${choice.title}) في ${room.titleAr} بتأثير ${formatCurrency(choice.impactAmount)}."
        )
    }

    fun applyDecision(
        state: SimulationState,
        comparison: DecisionComparison,
        chooseOptionA: Boolean
    ): SimulationState {
        val chosen = if (chooseOptionA) comparison.optionA else comparison.optionB
        val impact = chosen.monthlyImpact
        val tx = Transaction(
            id = "tx_dec_${UUID.randomUUID().toString().take(6)}",
            title = "قرار معتمد: ${chosen.title}",
            amount = kotlin.math.abs(impact),
            type = if (impact < 0) TransactionType.INCOME else TransactionType.EXPENSE,
            room = if (impact >= 0) RoomCategory.LIVING_ROOM else null,
            month = state.currentMonth,
            isRecurring = true
        )
        val balanceDelta = if (impact < 0) kotlin.math.abs(impact) else -impact
        return state.copy(
            availableBalance = max(0.0, state.availableBalance + balanceDelta),
            transactions = listOf(tx) + state.transactions,
            appliedDecisions = state.appliedDecisions + "${comparison.dilemma} ← ${chosen.title}",
            lastInsight = "تم اعتماد (${chosen.title}) وتحديث الميزانية الشهرية تلقائياً."
        )
    }

    fun buildMonthlyInsight(state: SimulationState): String {
        val income = calculateMonthlyIncome(state)
        val expenses = calculateMonthlyExpenses(state, includeVaultTransfers = false)
        val health = calculateHealthScore(state)
        val alerts = generateOverrunAlerts(state)
        return when {
            alerts.any { it.severity == CapStatus.EXCEEDED } -> {
                val roomName = alerts.first { it.severity == CapStatus.EXCEEDED }.room?.titleAr ?: "الميزانية"
                "تنبيه الشهر ${state.currentMonth}: تم تجاوز سقف $roomName، ومؤشر صحتك المالية الآن $health%."
            }
            income > expenses -> {
                val surplus = formatCurrency(income - expenses)
                "أداء ممتاز في الشهر ${state.currentMonth}! حققت فائضاً قدره $surplus بمؤشر صحة مالية $health%."
            }
            else -> {
                "في الشهر ${state.currentMonth} تساوى الصرف مع الدخل تقريباً؛ راجع سقف الغرف لتحسين مؤشر الصحة ($health%)."
            }
        }
    }
}
