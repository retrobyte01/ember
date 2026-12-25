package app.nivra

import app.nivra.core.money.MoneyFormatter
import app.nivra.domain.model.AppCurrency
import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatterTest {
    @Test
    fun formatsUsdEurGbpWithStandardGrouping() {
        assertEquals("$125,000", MoneyFormatter.format(125000_00L, AppCurrency.USD))
        assertEquals("€1,250.50", MoneyFormatter.format(1250_50L, AppCurrency.EUR))
        assertEquals("£12,345,678", MoneyFormatter.format(12345678_00L, AppCurrency.GBP))
        assertEquals("+ $500", MoneyFormatter.format(500_00L, AppCurrency.USD, includePlus = true, spacedSign = true))
        assertEquals("− £42.75", MoneyFormatter.format(-42_75L, AppCurrency.GBP, spacedSign = true))
    }

    @Test
    fun formatsInrWithIndianGrouping() {
        assertEquals("₹1,25,000", MoneyFormatter.format(125000_00L, AppCurrency.INR))
        assertEquals("₹12,34,56,789", MoneyFormatter.format(123456789_00L, AppCurrency.INR))
    }

    @Test
    fun parsesAllSupportedCurrencySymbols() {
        assertEquals(25000_00L, MoneyFormatter.parseToMinorUnits("$25,000"))
        assertEquals(1250_50L, MoneyFormatter.parseToMinorUnits("€ 1,250.50"))
        assertEquals(99_99L, MoneyFormatter.parseToMinorUnits("£99.99"))
        assertEquals(500_00L, MoneyFormatter.parseToMinorUnits("₹500"))
    }

    @Test
    fun evaluatesInlineArithmeticExpressionsSafely() {
        assertEquals(470_00L, MoneyFormatter.parseExpressionToMinorUnits("350+120"))
        assertEquals(750_50L, MoneyFormatter.parseExpressionToMinorUnits("1000-249.50"))
        assertEquals(50_00L, MoneyFormatter.parseExpressionToMinorUnits("20+30.50-0.50"))
        assertEquals(true, MoneyFormatter.hasArithmeticOperator("100+20"))
        assertEquals(false, MoneyFormatter.hasArithmeticOperator("100.50"))
        org.junit.Assert.assertNull(MoneyFormatter.parseExpressionToMinorUnits("100-500"))
        org.junit.Assert.assertNull(MoneyFormatter.parseExpressionToMinorUnits("100+"))
    }
}
