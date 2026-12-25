package app.ember.domain.model

enum class AppCurrency(
    val code: String,
    val symbol: String,
    val displayName: String,
    val regionLabel: String,
    val useIndianGrouping: Boolean
) {
    INR(
        code = "INR",
        symbol = "₹",
        displayName = "Indian Rupee",
        regionLabel = "India · 1,25,000",
        useIndianGrouping = true
    ),
    USD(
        code = "USD",
        symbol = "$",
        displayName = "US Dollar",
        regionLabel = "United States · 125,000",
        useIndianGrouping = false
    ),
    EUR(
        code = "EUR",
        symbol = "€",
        displayName = "Euro",
        regionLabel = "Europe · 125,000",
        useIndianGrouping = false
    ),
    GBP(
        code = "GBP",
        symbol = "£",
        displayName = "British Pound",
        regionLabel = "United Kingdom · 125,000",
        useIndianGrouping = false
    );

    companion object {
        fun fromCode(code: String?): AppCurrency =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: INR
    }
}
