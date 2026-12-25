package app.ember.core.money

import app.ember.domain.model.AppCurrency
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

object MoneyFormatter {
    const val MINUS_SIGN = "−"
    const val MAX_MINOR_UNITS = 99_999_999_999L

    fun format(
        minorUnits: Long,
        currency: AppCurrency = AppCurrency.INR,
        showDecimalsWhenZero: Boolean = false,
        includePlus: Boolean = false,
        spacedSign: Boolean = false
    ): String {
        val isNegative = minorUnits < 0L
        val absMinor = if (minorUnits == Long.MIN_VALUE) MAX_MINOR_UNITS else abs(minorUnits)
        val major = absMinor / 100L
        val rem = absMinor % 100L

        val grouped = if (currency.useIndianGrouping) {
            groupIndian(major.toString())
        } else {
            groupStandard(major.toString())
        }
        val decimalPart = if (rem != 0L || showDecimalsWhenZero) {
            ".${rem.toString().padStart(2, '0')}"
        } else {
            ""
        }

        val sep = if (spacedSign) " " else ""
        val sign = when {
            isNegative -> "$MINUS_SIGN$sep"
            includePlus && minorUnits > 0L -> "+$sep"
            else -> ""
        }
        return "$sign${currency.symbol}$grouped$decimalPart"
    }

    fun parseExpressionToMinorUnits(input: String): Long? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        if (!trimmed.contains('+') && !trimmed.contains('-')) {
            return parseToMinorUnits(trimmed)
        }
        val normalized = trimmed
            .replace("₹", "")
            .replace("$", "")
            .replace("€", "")
            .replace("£", "")
            .replace(",", "")
            .replace(" ", "")
        if (normalized.isEmpty()) return null

        var total = 0L
        var sign = 1L
        var idx = 0
        while (idx < normalized.length) {
            var end = idx
            while (end < normalized.length && normalized[end] != '+' && normalized[end] != '-') {
                end++
            }
            val token = normalized.substring(idx, end)
            val part = parseToMinorUnits(token) ?: return null
            val signedPart = part * sign
            total += signedPart
            if (total > MAX_MINOR_UNITS) return null
            if (end < normalized.length) {
                sign = if (normalized[end] == '-') -1L else 1L
                if (end == normalized.length - 1) return null
            }
            idx = end + 1
        }
        return if (total in 0L..MAX_MINOR_UNITS) total else null
    }

    fun hasArithmeticOperator(input: String): Boolean {
        val cleaned = input.trim()
        return cleaned.contains('+') || (cleaned.indexOf('-', startIndex = 1) > 0)
    }

    fun parseToMinorUnits(input: String): Long? {
        val cleaned = input
            .replace("₹", "")
            .replace("$", "")
            .replace("€", "")
            .replace("£", "")
            .replace(",", "")
            .replace(" ", "")
            .trim()
        if (cleaned.isEmpty()) return null
        if (!cleaned.matches(Regex("^\\d+(\\.\\d{0,2})?$"))) return null
        return try {
            val bd = BigDecimal(cleaned)
                .multiply(BigDecimal(100))
                .setScale(0, RoundingMode.UNNECESSARY)
            val result = bd.longValueExact()
            if (result < 0L || result > MAX_MINOR_UNITS) null else result
        } catch (_: Exception) {
            null
        }
    }

    fun toEditableAmount(minorUnits: Long): String {
        if (minorUnits == 0L) return "0"
        val major = minorUnits / 100L
        val rem = minorUnits % 100L
        return if (rem == 0L) major.toString() else "$major.${rem.toString().padStart(2, '0')}"
    }

    private fun groupIndian(digits: String): String {
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val parts = ArrayList<String>()
        var idx = rest.length
        while (idx > 0) {
            val start = (idx - 2).coerceAtLeast(0)
            parts.add(rest.substring(start, idx))
            idx = start
        }
        val sb = StringBuilder()
        for (i in parts.lastIndex downTo 0) {
            sb.append(parts[i])
            sb.append(',')
        }
        sb.append(lastThree)
        return sb.toString()
    }

    private fun groupStandard(digits: String): String {
        if (digits.length <= 3) return digits
        val parts = ArrayList<String>()
        var idx = digits.length
        while (idx > 0) {
            val start = (idx - 3).coerceAtLeast(0)
            parts.add(digits.substring(start, idx))
            idx = start
        }
        val sb = StringBuilder()
        for (i in parts.lastIndex downTo 0) {
            sb.append(parts[i])
            if (i > 0) sb.append(',')
        }
        return sb.toString()
    }
}
