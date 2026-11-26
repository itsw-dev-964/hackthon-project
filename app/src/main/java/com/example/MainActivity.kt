package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.engine.BudgetEngine
import com.example.ui.components.AddSavingsGoalBottomSheet
import com.example.ui.components.AddTransactionBottomSheet
import com.example.ui.components.ChallengeModalDialog
import com.example.ui.components.CompactFinTechTopBar
import com.example.ui.components.ResetConfirmDialog
import com.example.ui.components.RoomDetailBottomSheet
import com.example.ui.screens.ComparatorScreen
import com.example.ui.screens.ForecastsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.BaytiAlThakiTheme
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.BudgetViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or ViewModel creation
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            BaytiAlThakiTheme {
                BaytiAlThakiApp()
            }
        }
    }
}

@Composable
fun BaytiAlThakiApp(
    viewModel: BudgetViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    // Handle system back on non-home tabs
    BackHandler(enabled = uiState.selectedTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    val state = uiState.state
    val healthScore = remember(state) { BudgetEngine.calculateHealthScore(state) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate950),
        contentAlignment = Alignment.TopCenter
    ) {
        Scaffold(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            containerColor = Slate950,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CompactFinTechTopBar(
                    currentMonth = state.currentMonth,
                    availableBalance = state.availableBalance,
                    healthScore = healthScore,
                    onResetClick = { viewModel.setShowResetDialog(true) }
                )
            },
            floatingActionButton = {
                if (uiState.selectedTab == AppTab.HOME || uiState.selectedTab == AppTab.TRANSACTIONS) {
                    FloatingActionButton(
                        onClick = { viewModel.setShowAddTransaction(true) },
                        containerColor = Emerald500,
                        contentColor = Slate950,
                        modifier = Modifier.testTag("fab_add_transaction")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.add_transaction_cd)
                        )
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Slate900,
                    tonalElevation = 4.dp
                ) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Emerald400,
                        selectedTextColor = Emerald400,
                        indicatorColor = Emerald500.copy(alpha = 0.18f),
                        unselectedIconColor = Slate400,
                        unselectedTextColor = Slate400
                    )

                    NavigationBarItem(
                        selected = uiState.selectedTab == AppTab.HOME,
                        onClick = { viewModel.selectTab(AppTab.HOME) },
                        icon = { Icon(Icons.Rounded.Home, contentDescription = stringResource(R.string.nav_home)) },
                        label = { Text(stringResource(R.string.nav_home), fontWeight = FontWeight.SemiBold) },
                        colors = navColors,
                        modifier = Modifier.testTag("nav_tab_home")
                    )
                    NavigationBarItem(
                        selected = uiState.selectedTab == AppTab.TRANSACTIONS,
                        onClick = { viewModel.selectTab(AppTab.TRANSACTIONS) },
                        icon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = stringResource(R.string.nav_transactions)) },
                        label = { Text(stringResource(R.string.nav_transactions), fontWeight = FontWeight.SemiBold) },
                        colors = navColors,
                        modifier = Modifier.testTag("nav_tab_transactions")
                    )
                    NavigationBarItem(
                        selected = uiState.selectedTab == AppTab.FORECASTS,
                        onClick = { viewModel.selectTab(AppTab.FORECASTS) },
                        icon = { Icon(Icons.Rounded.TrendingUp, contentDescription = stringResource(R.string.nav_forecasts)) },
                        label = { Text(stringResource(R.string.nav_forecasts), fontWeight = FontWeight.SemiBold) },
                        colors = navColors,
                        modifier = Modifier.testTag("nav_tab_forecasts")
                    )
                    NavigationBarItem(
                        selected = uiState.selectedTab == AppTab.COMPARATOR,
                        onClick = { viewModel.selectTab(AppTab.COMPARATOR) },
                        icon = { Icon(Icons.Rounded.Balance, contentDescription = stringResource(R.string.nav_comparator)) },
                        label = { Text(stringResource(R.string.nav_comparator), fontWeight = FontWeight.SemiBold) },
                        colors = navColors,
                        modifier = Modifier.testTag("nav_tab_comparator")
                    )
                }
            }
        ) { innerPadding ->
            val contentModifier = Modifier.padding(innerPadding)
            when (uiState.selectedTab) {
                AppTab.HOME -> HomeScreen(
                    state = state,
                    onRoomClick = viewModel::openRoomSheet,
                    onAdvanceMonth = viewModel::advanceMonthAndTriggerChallenge,
                    onTriggerChallenge = viewModel::triggerEmergencyChallenge,
                    modifier = contentModifier
                )

                AppTab.TRANSACTIONS -> TransactionsScreen(
                    state = state,
                    onDeleteTransaction = viewModel::deleteTransaction,
                    onContributeGoal = { goalId -> viewModel.contributeToGoal(goalId, 250.0) },
                    onOpenAddGoal = { viewModel.setShowAddGoal(true) },
                    modifier = contentModifier
                )

                AppTab.FORECASTS -> ForecastsScreen(
                    state = state,
                    modifier = contentModifier
                )

                AppTab.COMPARATOR -> ComparatorScreen(
                    state = state,
                    isEvaluating = uiState.isEvaluatingDecision,
                    errorMessage = uiState.decisionErrorMessage,
                    hasFallback = uiState.pendingFallbackComparison != null,
                    onEvaluate = viewModel::evaluateDecision,
                    onUseFallback = viewModel::useFallbackComparison,
                    onAdoptOption = viewModel::adoptDecision,
                    modifier = contentModifier
                )
            }
        }

        // Room Detail & Cap Editor Bottom Sheet
        uiState.selectedRoomForSheet?.let { selectedRoom ->
            val roomTx = state.transactions.filter {
                it.month == state.currentMonth && it.room == selectedRoom
            }
            RoomDetailBottomSheet(
                room = selectedRoom,
                currentCap = BudgetEngine.getCapLimit(state, selectedRoom),
                spentThisMonth = BudgetEngine.calculateRoomSpent(state, selectedRoom),
                roomTransactions = roomTx,
                onSaveCap = { newLimit -> viewModel.updateSpendingCap(selectedRoom, newLimit) },
                onDismiss = viewModel::dismissRoomSheet
            )
        }

        // Quick Add Transaction Bottom Sheet
        if (uiState.showAddTransactionSheet) {
            AddTransactionBottomSheet(
                onAdd = viewModel::addTransaction,
                onDismiss = { viewModel.setShowAddTransaction(false) }
            )
        }

        // Add Savings Goal Bottom Sheet
        if (uiState.showAddGoalSheet) {
            AddSavingsGoalBottomSheet(
                onAddGoal = viewModel::addSavingsGoal,
                onDismiss = { viewModel.setShowAddGoal(false) }
            )
        }

        // Dynamic AI Household Challenge Modal
        ChallengeModalDialog(
            isLoading = uiState.isGeneratingChallenge,
            challenge = state.activeChallenge,
            errorMessage = uiState.challengeErrorMessage,
            hasFallback = uiState.pendingFallbackChallenge != null,
            onSelectChoice = viewModel::applyChallengeChoice,
            onUseFallback = viewModel::useFallbackChallenge,
            onRetry = viewModel::triggerEmergencyChallenge,
            onDismiss = viewModel::dismissChallengeModal
        )

        // Reset Confirmation Dialog
        if (uiState.showResetConfirmDialog) {
            ResetConfirmDialog(
                onConfirm = {
                    viewModel.setShowResetDialog(false)
                    viewModel.resetToDemo()
                },
                onDismiss = { viewModel.setShowResetDialog(false) }
            )
        }
    }
}
