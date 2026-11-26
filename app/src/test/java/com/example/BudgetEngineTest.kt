package com.example

import com.example.engine.BudgetEngine
import com.example.model.CapStatus
import com.example.model.RoomCategory
import com.example.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetEngineTest {

    @Test
    fun `initial demo state detects warning and exceeded rooms accurately`() {
        val state = BudgetEngine.createInitialDemoState()

        val garageSpent = BudgetEngine.calculateRoomSpent(state, RoomCategory.GARAGE)
        val garageCap = BudgetEngine.getCapLimit(state, RoomCategory.GARAGE)
        assertEquals(CapStatus.EXCEEDED, BudgetEngine.getCapStatus(garageSpent, garageCap))

        val kitchenSpent = BudgetEngine.calculateRoomSpent(state, RoomCategory.KITCHEN)
        val kitchenCap = BudgetEngine.getCapLimit(state, RoomCategory.KITCHEN)
        assertEquals(CapStatus.WARNING, BudgetEngine.getCapStatus(kitchenSpent, kitchenCap))

        val alerts = BudgetEngine.generateOverrunAlerts(state)
        assertTrue(alerts.any { it.room == RoomCategory.GARAGE && it.severity == CapStatus.EXCEEDED })
        assertTrue(alerts.any { it.room == RoomCategory.KITCHEN && it.severity == CapStatus.WARNING })
    }

    @Test
    fun `health score stays bounded and 6-month forecast produces 6 months`() {
        val state = BudgetEngine.createInitialDemoState()
        val score = BudgetEngine.calculateHealthScore(state)
        assertTrue(score in 0..100)

        val forecast = BudgetEngine.generateSixMonthForecast(state)
        assertEquals(6, forecast.size)
        assertEquals(state.currentMonth + 1, forecast.first().month)
        assertEquals(state.currentMonth + 6, forecast.last().month)
    }

    @Test
    fun `advanceMonth increments month and updates savings goals`() {
        val initial = BudgetEngine.createInitialDemoState()
        val firstGoalBefore = initial.savingsGoals.first().currentAmount

        val next = BudgetEngine.advanceMonth(initial)
        assertEquals(initial.currentMonth + 1, next.currentMonth)
        assertTrue(next.savingsGoals.first().currentAmount > firstGoalBefore)
        assertEquals(initial.history.size + 1, next.history.size)
    }

    @Test
    fun `adding and deleting transaction updates balance cleanly`() {
        val initial = BudgetEngine.createInitialDemoState()
        val afterExpense = BudgetEngine.addTransaction(
            state = initial,
            title = "اختبار",
            amount = 500.0,
            type = TransactionType.EXPENSE,
            room = RoomCategory.STUDY,
            isRecurring = false
        )
        assertEquals(initial.availableBalance - 500.0, afterExpense.availableBalance, 0.01)

        val addedId = afterExpense.transactions.first().id
        val afterDelete = BudgetEngine.deleteTransaction(afterExpense, addedId)
        assertEquals(initial.availableBalance, afterDelete.availableBalance, 0.01)
    }
}
