package com.vanlinux.calculadoradegastos

import java.math.BigDecimal

enum class BudgetLevel { GREEN, YELLOW, INTENSE_YELLOW, RED }

// Project the net consumption AFTER the pending expense; values are integer cents.
fun budgetLevel(budget: Long, balance: Long, pendingExpense: Long): BudgetLevel {
    require(budget > 0 && pendingExpense >= 0)
    val base = BigDecimal.valueOf(budget)
    val used = base.subtract(BigDecimal.valueOf(balance)).add(BigDecimal.valueOf(pendingExpense))
    val scaled = used.multiply(BigDecimal.valueOf(100))
    return when {
        scaled < base.multiply(BigDecimal.valueOf(50)) -> BudgetLevel.GREEN
        scaled < base.multiply(BigDecimal.valueOf(80)) -> BudgetLevel.YELLOW
        scaled < base.multiply(BigDecimal.valueOf(90)) -> BudgetLevel.INTENSE_YELLOW
        else -> BudgetLevel.RED
    }
}
