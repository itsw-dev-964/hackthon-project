package com.example.model

import com.squareup.moshi.JsonClass

enum class RoomCategory(
    val titleAr: String,
    val subtitleAr: String
) {
    KITCHEN("المطبخ", "الغذاء والبقالة"),
    LIVING_ROOM("غرفة المعيشة", "الفواتير والترفيه"),
    GARAGE("الكراج", "المواصلات والوقود"),
    STUDY("غرفة الدراسة", "التعليم والصحة"),
    VAULT("خزنة الادخار", "الأهداف والطوارئ");

    companion object {
        fun fromNameOrDefault(name: String?): RoomCategory {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: LIVING_ROOM
        }
    }
}

enum class TransactionType {
    INCOME,
    EXPENSE
}

enum class CapStatus {
    SAFE,
    WARNING,
    EXCEEDED
}

enum class RiskLevel(val labelAr: String) {
    LOW("مخاطرة منخفضة"),
    MEDIUM("مخاطرة متوسطة"),
    HIGH("مخاطرة مرتفعة");

    companion object {
        fun fromNameOrDefault(name: String?): RiskLevel {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: MEDIUM
        }
    }
}

@JsonClass(generateAdapter = true)
data class Transaction(
    val id: String,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val room: RoomCategory? = null,
    val month: Int,
    val isRecurring: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class SpendingCap(
    val room: RoomCategory,
    val limit: Double
)

@JsonClass(generateAdapter = true)
data class SavingsGoal(
    val id: String,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val monthlyContribution: Double,
    val iconKey: String = "shield"
)

@JsonClass(generateAdapter = true)
data class MonthHistoryPoint(
    val month: Int,
    val label: String,
    val income: Double,
    val expenses: Double,
    val cumulativeSavings: Double,
    val healthScore: Int
)

@JsonClass(generateAdapter = true)
data class ChallengeChoice(
    val id: String,
    val title: String,
    val description: String,
    val impactAmount: Double,
    val impactType: String, // "EXPENSE", "SAVINGS", "INCOME"
    val targetRoom: RoomCategory,
    val healthDelta: Int
)

@JsonClass(generateAdapter = true)
data class HouseholdChallenge(
    val id: String,
    val title: String,
    val description: String,
    val targetRoom: RoomCategory,
    val choices: List<ChallengeChoice>,
    val isFromAi: Boolean = true
)

@JsonClass(generateAdapter = true)
data class DecisionOption(
    val title: String,
    val monthlyImpact: Double,
    val savingsDelayMonths: Int,
    val riskLevel: RiskLevel,
    val pros: List<String>,
    val cons: List<String>
)

@JsonClass(generateAdapter = true)
data class DecisionComparison(
    val id: String,
    val dilemma: String,
    val optionA: DecisionOption,
    val optionB: DecisionOption,
    val recommendedOption: String, // "A" or "B"
    val verdict: String,
    val isFromAi: Boolean = true
)

@JsonClass(generateAdapter = true)
data class BudgetAlert(
    val id: String,
    val title: String,
    val message: String,
    val severity: CapStatus,
    val room: RoomCategory? = null
)

@JsonClass(generateAdapter = true)
data class SimulationState(
    val currentMonth: Int,
    val availableBalance: Double,
    val monthlySalary: Double,
    val transactions: List<Transaction>,
    val spendingCaps: List<SpendingCap>,
    val savingsGoals: List<SavingsGoal>,
    val history: List<MonthHistoryPoint>,
    val activeChallenge: HouseholdChallenge? = null,
    val lastInsight: String = "ميزانيتك متوازنة إجمالاً، لكن مصاريف الكراج تجاوزت الحد المسموح والمطبخ يقترب من السقف.",
    val recentComparison: DecisionComparison? = null,
    val appliedDecisions: List<String> = emptyList()
)
