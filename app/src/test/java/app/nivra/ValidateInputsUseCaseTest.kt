package app.nivra

import app.nivra.domain.usecase.ValidateInputsUseCase
import app.nivra.domain.usecase.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateInputsUseCaseTest {
    private val validator = ValidateInputsUseCase()

    @Test
    fun rejectsPaymentGreaterThanRemaining() {
        val result = validator.validatePayment("3500", remainingPaise = 3000_00L)
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun acceptsExactRemainingPayment() {
        val result = validator.validatePayment("3000", remainingPaise = 3000_00L)
        assertEquals(ValidationResult.Valid(3000_00L), result)
    }

    @Test
    fun rejectsZeroOrBlankTransactionAmount() {
        assertTrue(validator.validatePositiveAmount("") is ValidationResult.Invalid)
        assertTrue(validator.validatePositiveAmount("0") is ValidationResult.Invalid)
        assertEquals(ValidationResult.Valid(2550L), validator.validatePositiveAmount("25.50"))
    }

    @Test
    fun allowsBlankOpeningBalanceAsZero() {
        assertEquals(ValidationResult.Valid(0L), validator.validateOpeningBalance(""))
    }

    @Test
    fun rejectsDueDateBeforeIouDate() {
        assertTrue(validator.validateDueDate(100, 99) is ValidationResult.Invalid)
        assertEquals(ValidationResult.Valid(100L), validator.validateDueDate(100, 100))
    }

    @Test
    fun acceptsArithmeticExpressionsAndRejectsNegativeResult() {
        assertEquals(ValidationResult.Valid(450_00L), validator.validatePositiveAmount("300+150"))
        assertEquals(ValidationResult.Valid(225_00L), validator.validateOpeningBalance("500-275"))
        assertTrue(validator.validatePositiveAmount("100-100") is ValidationResult.Invalid)
        assertTrue(validator.validatePositiveAmount("50-120") is ValidationResult.Invalid)
    }
}
