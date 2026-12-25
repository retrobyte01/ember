package app.ember.domain.model

data class FinanceSummary(
    val openingBalancePaise: Long = 0L,
    val totalIncomePaise: Long = 0L,
    val totalExpensePaise: Long = 0L,
    val availableBalancePaise: Long = 0L,
    val monthIncomePaise: Long = 0L,
    val monthExpensePaise: Long = 0L,
    val owedToMePaise: Long = 0L,
    val iOwePaise: Long = 0L,
    val overdueCount: Int = 0
) {
    val potentialBalancePaise: Long
        get() = availableBalancePaise + owedToMePaise - iOwePaise

    val monthNetPaise: Long
        get() = monthIncomePaise - monthExpensePaise
}
