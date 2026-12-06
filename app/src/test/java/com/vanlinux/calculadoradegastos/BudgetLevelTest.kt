package com.vanlinux.calculadoradegastos

import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetLevelTest {
    @Test fun exactThresholds() {
        val b=10000L
        for ((used,level) in listOf(
            0L to BudgetLevel.GREEN, 4999L to BudgetLevel.GREEN,
            5000L to BudgetLevel.YELLOW, 7999L to BudgetLevel.YELLOW,
            8000L to BudgetLevel.INTENSE_YELLOW, 8999L to BudgetLevel.INTENSE_YELLOW,
            9000L to BudgetLevel.RED, 10000L to BudgetLevel.RED,
            12500L to BudgetLevel.RED
        )) assertEquals(level,budgetLevel(b,b,used))
    }
    @Test fun includesPreviousExpensesAndIncome() {
        assertEquals(BudgetLevel.GREEN,budgetLevel(10000,6000,999))
        assertEquals(BudgetLevel.YELLOW,budgetLevel(10000,6000,1000))
        assertEquals(BudgetLevel.RED,budgetLevel(10000,1200,200))
        assertEquals(BudgetLevel.GREEN,budgetLevel(10000,12000,6000))
    }
}
