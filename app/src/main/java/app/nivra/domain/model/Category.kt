package app.nivra.domain.model

enum class CategoryId(
    val id: String,
    val label: String,
    val forExpense: Boolean,
    val forIncome: Boolean
) {
    // Expenses
    FOOD("food", "Food", true, false),
    TRANSPORT("transport", "Transport", true, false),
    SHOPPING("shopping", "Shopping", true, false),
    EDUCATION("education", "Education", true, false),
    ENTERTAINMENT("entertainment", "Entertainment", true, false),
    BILLS("bills", "Bills", true, false),
    HEALTH("health", "Health", true, false),
    SUBSCRIPTIONS("subscriptions", "Subscriptions", true, false),

    // Income
    SALARY("salary", "Salary", false, true),
    POCKET_MONEY("pocket_money", "Pocket Money", false, true),
    FREELANCE("freelance", "Freelance", false, true),
    GIFT("gift", "Gift", false, true),
    REFUND("refund", "Refund", false, true),

    // Shared
    OTHER("other", "Other", true, true);

    companion object {
        val expenseCategories: List<CategoryId> = entries.filter { it.forExpense }
        val incomeCategories: List<CategoryId> = entries.filter { it.forIncome }

        fun fromId(id: String): CategoryId =
            entries.firstOrNull { it.id == id } ?: OTHER

        fun forType(type: TransactionType): List<CategoryId> =
            if (type == TransactionType.EXPENSE) expenseCategories else incomeCategories
    }
}
