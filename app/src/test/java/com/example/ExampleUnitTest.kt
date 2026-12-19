package com.example

import com.example.data.local.DemoDataSeeder
import com.example.data.model.DatePeriodFilter
import com.example.data.model.EarningEntity
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.data.model.SavingsGoalEntity
import com.example.domain.FinancialCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun netEarningsEqualsGrossMinusExpenses() {
        val earnings = listOf(
            EarningEntity(id = 1, amount = 1200.0, dateMillis = DemoDataSeeder.daysAgoMillis(0), platform = "Swiggy", workHours = 8.0),
            EarningEntity(id = 2, amount = 800.0, dateMillis = DemoDataSeeder.daysAgoMillis(1), platform = "Zomato", workHours = 6.0)
        )
        val expenses = listOf(
            ExpenseEntity(id = 1, amount = 300.0, category = ExpenseCategory.FUEL.name, dateMillis = DemoDataSeeder.daysAgoMillis(0)),
            ExpenseEntity(id = 2, amount = 200.0, category = ExpenseCategory.FOOD.name, dateMillis = DemoDataSeeder.daysAgoMillis(1))
        )
        val goals = listOf(
            SavingsGoalEntity(id = 1, name = "Emergency Savings", targetAmount = 10000.0, savedAmount = 3000.0, targetDateMillis = DemoDataSeeder.daysFromNowMillis(70))
        )

        val summary = FinancialCalculator.compute(
            earnings = earnings,
            expenses = expenses,
            savingsGoals = goals,
            selectedPeriod = DatePeriodFilter.ALL_TIME
        )

        assertEquals(2000.0, summary.allTimeEarnings, 0.01)
        assertEquals(500.0, summary.allTimeExpenses, 0.01)
        assertEquals(1500.0, summary.allTimeNetEarnings, 0.01)
        assertEquals(75.0, summary.savingsRatioPercent, 0.01)
        assertEquals(30.0, summary.savingsProgressPercent, 0.01)
        assertTrue(summary.hasEnoughDataForInsights)
        assertTrue(summary.insights.isNotEmpty())
    }

    @Test
    fun insufficientDataGatesInsights() {
        val summary = FinancialCalculator.compute(
            earnings = listOf(EarningEntity(id = 1, amount = 500.0, dateMillis = DemoDataSeeder.daysAgoMillis(0), platform = "Swiggy")),
            expenses = emptyList(),
            savingsGoals = emptyList(),
            selectedPeriod = DatePeriodFilter.THIS_WEEK
        )
        assertFalse(summary.hasEnoughDataForInsights)
        assertTrue(summary.insights.isEmpty())
    }

    @Test
    fun weeklySavingsNeededIsComputedAccurately() {
        val goal = SavingsGoalEntity(
            id = 1,
            name = "Emergency Savings",
            targetAmount = 10000.0,
            savedAmount = 3000.0,
            targetDateMillis = DemoDataSeeder.daysFromNowMillis(70)
        )
        val weekly = FinancialCalculator.calculateWeeklySavingsNeeded(goal)
        assertEquals(700.0, weekly, 25.0)
    }
}
