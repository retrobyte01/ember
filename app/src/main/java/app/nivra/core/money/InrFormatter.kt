package app.nivra.core.money

import app.nivra.domain.model.AppCurrency

object InrFormatter {
    const val RUPEE_SYMBOL = "₹"
    const val MINUS_SIGN = MoneyFormatter.MINUS_SIGN
    const val MAX_PAISE = MoneyFormatter.MAX_MINOR_UNITS

    fun format(
        paise: Long,
        showDecimalsWhenZero: Boolean = false,
        includePlus: Boolean = false,
        spacedSign: Boolean = false
    ): String = MoneyFormatter.format(
        minorUnits = paise,
        currency = AppCurrency.INR,
        showDecimalsWhenZero = showDecimalsWhenZero,
        includePlus = includePlus,
        spacedSign = spacedSign
    )

    fun parseRupeesToPaise(input: String): Long? = MoneyFormatter.parseToMinorUnits(input)

    fun toEditableRupees(paise: Long): String = MoneyFormatter.toEditableAmount(paise)
}
