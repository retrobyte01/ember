package app.nivra

import app.nivra.core.money.InrFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InrFormatterTest {
    @Test
    fun formatsIndianGroupingProperly() {
        assertEquals("₹0", InrFormatter.format(0L))
        assertEquals("₹500", InrFormatter.format(500_00L))
        assertEquals("₹2,500", InrFormatter.format(2500_00L))
        assertEquals("₹25,000", InrFormatter.format(25000_00L))
        assertEquals("₹1,25,000", InrFormatter.format(125000_00L))
        assertEquals("₹12,34,56,789", InrFormatter.format(123456789_00L))
    }

    @Test
    fun formatsPaiseDecimalsWhenNonZero() {
        assertEquals("₹25.50", InrFormatter.format(2550L))
        assertEquals("₹1,250.05", InrFormatter.format(125005L))
        assertEquals("₹500.00", InrFormatter.format(50000L, showDecimalsWhenZero = true))
    }

    @Test
    fun formatsSignedAmounts() {
        assertEquals("+ ₹2,000", InrFormatter.format(2000_00L, includePlus = true, spacedSign = true))
        assertEquals("− ₹350", InrFormatter.format(-350_00L, spacedSign = true))
        assertEquals("−₹350", InrFormatter.format(-350_00L))
        assertEquals("₹0", InrFormatter.format(0L, includePlus = true))
    }

    @Test
    fun parsesValidRupeesStringsToExactPaise() {
        assertEquals(25000_00L, InrFormatter.parseRupeesToPaise("25000"))
        assertEquals(25000_00L, InrFormatter.parseRupeesToPaise("₹ 25,000"))
        assertEquals(2550L, InrFormatter.parseRupeesToPaise("25.50"))
        assertEquals(2550L, InrFormatter.parseRupeesToPaise("25.5"))
        assertEquals(125005L, InrFormatter.parseRupeesToPaise("1,250.05"))
        assertEquals(0L, InrFormatter.parseRupeesToPaise("0"))
    }

    @Test
    fun rejectsInvalidInputs() {
        assertNull(InrFormatter.parseRupeesToPaise(""))
        assertNull(InrFormatter.parseRupeesToPaise("abc"))
        assertNull(InrFormatter.parseRupeesToPaise("-100"))
        assertNull(InrFormatter.parseRupeesToPaise("12.345"))
        assertNull(InrFormatter.parseRupeesToPaise("999999999999"))
    }
}
