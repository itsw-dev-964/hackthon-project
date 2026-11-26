package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiOutcome
import com.example.ai.GeminiBudgetService
import com.example.data.BudgetPreferencesRepository
import com.example.engine.BudgetEngine
import com.example.model.ChallengeChoice
import com.example.model.DecisionComparison
import com.example.model.HouseholdChallenge
import com.example.model.RoomCategory
import com.example.model.SimulationState
import com.example.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    TRANSACTIONS,
    FORECASTS,
    COMPARATOR
}

data class BudgetUiState(
    val isLoadingInitial: Boolean = true,
    val state: SimulationState = BudgetEngine.createInitialDemoState(),
    val selectedTab: AppTab = AppTab.HOME,
    val selectedRoomForSheet: RoomCategory? = null,
    val showAddTransactionSheet: Boolean = false,
    val showAddGoalSheet: Boolean = false,
    val showResetConfirmDialog: Boolean = false,
    val isGeneratingChallenge: Boolean = false,
    val challengeErrorMessage: String? = null,
    val pendingFallbackChallenge: HouseholdChallenge? = null,
    val isEvaluatingDecision: Boolean = false,
    val decisionErrorMessage: String? = null,
    val pendingFallbackComparison: DecisionComparison? = null,
    val statusBannerMessage: String? = null
)

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BudgetPreferencesRepository(application.applicationContext)
    private val geminiService = GeminiBudgetService()

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.loadState()
            _uiState.update { it.copy(isLoadingInitial = false, state = loaded) }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun openRoomSheet(room: RoomCategory) {
        _uiState.update { it.copy(selectedRoomForSheet = room) }
    }

    fun dismissRoomSheet() {
        _uiState.update { it.copy(selectedRoomForSheet = null) }
    }

    fun setShowAddTransaction(show: Boolean) {
        _uiState.update { it.copy(showAddTransactionSheet = show) }
    }

    fun setShowAddGoal(show: Boolean) {
        _uiState.update { it.copy(showAddGoalSheet = show) }
    }

    fun setShowResetDialog(show: Boolean) {
        _uiState.update { it.copy(showResetConfirmDialog = show) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    private fun commitState(transform: (SimulationState) -> SimulationState) {
        val next = transform(_uiState.value.state)
        _uiState.update { it.copy(state = next) }
        viewModelScope.launch {
            repository.saveState(next)
        }
    }

    fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        room: RoomCategory?,
        isRecurring: Boolean
    ) {
        if (title.isBlank() || amount <= 0.0) return
        commitState { current ->
            BudgetEngine.addTransaction(current, title.trim(), amount, type, room, isRecurring)
        }
        _uiState.update {
            it.copy(
                showAddTransactionSheet = false,
                statusBannerMessage = "تمت إضافة المعاملة بنجاح"
            )
        }
    }

    fun deleteTransaction(id: String) {
        commitState { current ->
            BudgetEngine.deleteTransaction(current, id)
        }
    }

    fun updateSpendingCap(room: RoomCategory, newLimit: Double) {
        commitState { current ->
            BudgetEngine.updateSpendingCap(current, room, newLimit)
        }
        _uiState.update {
            it.copy(
                selectedRoomForSheet = null,
                statusBannerMessage = "تم تحديث سقف ${room.titleAr}"
            )
        }
    }

    fun contributeToGoal(goalId: String, amount: Double = 250.0) {
        commitState { current ->
            BudgetEngine.contributeToGoal(current, goalId, amount)
        }
        _uiState.update {
            it.copy(statusBannerMessage = "تم إيداع ${BudgetEngine.formatCurrency(amount)} في الهدف")
        }
    }

    fun addSavingsGoal(title: String, targetAmount: Double, monthlyContribution: Double) {
        if (title.isBlank() || targetAmount <= 0.0) return
        commitState { current ->
            BudgetEngine.addSavingsGoal(current, title.trim(), targetAmount, monthlyContribution)
        }
        _uiState.update {
            it.copy(
                showAddGoalSheet = false,
                statusBannerMessage = "تمت إضافة هدف ادخار جديد"
            )
        }
    }

    fun advanceMonthAndTriggerChallenge() {
        val advanced = BudgetEngine.advanceMonth(_uiState.value.state).let { next ->
            next.copy(lastInsight = BudgetEngine.buildMonthlyInsight(next))
        }
        _uiState.update { it.copy(state = advanced) }
        viewModelScope.launch {
            repository.saveState(advanced)
        }

        // Trigger AI Household Challenge modal (single AI call to conserve RPM quota)
        triggerEmergencyChallenge()
    }

    fun triggerEmergencyChallenge() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingChallenge = true,
                    challengeErrorMessage = null,
                    pendingFallbackChallenge = null
                )
            }
            when (val outcome = geminiService.generateHouseholdChallenge(_uiState.value.state)) {
                is AiOutcome.Success -> {
                    val updated = _uiState.value.state.copy(activeChallenge = outcome.data)
                    _uiState.update {
                        it.copy(
                            isGeneratingChallenge = false,
                            state = updated
                        )
                    }
                    repository.saveState(updated)
                }

                is AiOutcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isGeneratingChallenge = false,
                            challengeErrorMessage = outcome.message,
                            pendingFallbackChallenge = outcome.fallback
                        )
                    }
                }
            }
        }
    }

    fun useFallbackChallenge() {
        val fallback = _uiState.value.pendingFallbackChallenge ?: return
        commitState { it.copy(activeChallenge = fallback) }
        _uiState.update {
            it.copy(
                challengeErrorMessage = null,
                pendingFallbackChallenge = null
            )
        }
    }

    fun applyChallengeChoice(choice: ChallengeChoice) {
        val challenge = _uiState.value.state.activeChallenge ?: return
        commitState { current ->
            BudgetEngine.applyChallengeChoice(current, challenge, choice)
        }
        _uiState.update {
            it.copy(statusBannerMessage = "تم تطبيق قرار التحدي: ${choice.title}")
        }
    }

    fun dismissChallengeModal() {
        commitState { it.copy(activeChallenge = null) }
        _uiState.update {
            it.copy(
                isGeneratingChallenge = false,
                challengeErrorMessage = null,
                pendingFallbackChallenge = null
            )
        }
    }

    fun evaluateDecision(dilemma: String) {
        val trimmed = dilemma.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isEvaluatingDecision = true,
                    decisionErrorMessage = null,
                    pendingFallbackComparison = null
                )
            }
            when (val outcome = geminiService.evaluateDecision(trimmed, _uiState.value.state)) {
                is AiOutcome.Success -> {
                    val updated = _uiState.value.state.copy(recentComparison = outcome.data)
                    _uiState.update {
                        it.copy(
                            isEvaluatingDecision = false,
                            state = updated
                        )
                    }
                    repository.saveState(updated)
                }

                is AiOutcome.Error -> {
                    val updated = _uiState.value.state.copy(recentComparison = outcome.fallback)
                    _uiState.update {
                        it.copy(
                            isEvaluatingDecision = false,
                            state = updated,
                            decisionErrorMessage = outcome.message,
                            pendingFallbackComparison = null
                        )
                    }
                    repository.saveState(updated)
                }
            }
        }
    }

    fun useFallbackComparison() {
        val fallback = _uiState.value.pendingFallbackComparison ?: return
        commitState { it.copy(recentComparison = fallback) }
        _uiState.update {
            it.copy(
                decisionErrorMessage = null,
                pendingFallbackComparison = null
            )
        }
    }

    fun adoptDecision(chooseOptionA: Boolean) {
        val comparison = _uiState.value.state.recentComparison ?: return
        commitState { current ->
            BudgetEngine.applyDecision(current, comparison, chooseOptionA)
        }
        _uiState.update {
            it.copy(statusBannerMessage = "تم اعتماد القرار وتحديث ميزانيتك الشهرية")
        }
    }

    fun resetToDemo() {
        viewModelScope.launch {
            val fresh = repository.resetToDemo()
            _uiState.update {
                BudgetUiState(
                    isLoadingInitial = false,
                    state = fresh,
                    selectedTab = AppTab.HOME,
                    statusBannerMessage = "تمت إعادة ضبط البيانات التجريبية"
                )
            }
        }
    }
}
