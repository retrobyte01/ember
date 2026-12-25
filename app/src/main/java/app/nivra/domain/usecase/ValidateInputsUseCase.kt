package app.nivra.domain.usecase

import app.nivra.core.money.MoneyFormatter
import app.nivra.domain.model.AppCurrency

sealed class ValidationResult<out T> {
    data class Valid<T>(val value: T) : ValidationResult<T>()
    data class Invalid(val message: String) : ValidationResult<Nothing>()
}

class ValidateInputsUseCase {

    fun validateOpeningBalance(input: String): ValidationResult<Long> {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ValidationResult.Valid(0L)
        val paise = MoneyFormatter.parseExpressionToMinorUnits(trimmed)
            ?: return ValidationResult.Invalid("Enter a valid amount (up to 2 decimals)")
        return ValidationResult.Valid(paise)
    }

    fun validatePositiveAmount(input: String): ValidationResult<Long> {
        if (input.isBlank()) return ValidationResult.Invalid("Amount is required")
        val paise = MoneyFormatter.parseExpressionToMinorUnits(input)
            ?: return ValidationResult.Invalid("Enter a valid amount (up to 2 decimals)")
        if (paise <= 0L) return ValidationResult.Invalid("Amount must be greater than 0")
        return ValidationResult.Valid(paise)
    }

    fun validatePersonName(input: String): ValidationResult<String> {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ValidationResult.Invalid("Enter the person's name")
        if (trimmed.length > 60) return ValidationResult.Invalid("Name is too long (max 60 characters)")
        return ValidationResult.Valid(trimmed)
    }

    fun validateReason(input: String): ValidationResult<String> {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ValidationResult.Invalid("Add a short reason for this IOU")
        if (trimmed.length > 100) return ValidationResult.Invalid("Reason is too long (max 100 characters)")
        return ValidationResult.Valid(trimmed)
    }

    fun validateDueDate(createdEpochDay: Long, dueEpochDay: Long?): ValidationResult<Long?> {
        if (dueEpochDay != null && dueEpochDay < createdEpochDay) {
            return ValidationResult.Invalid("Due date cannot be before the IOU date")
        }
        return ValidationResult.Valid(dueEpochDay)
    }

    fun validatePayment(
        input: String,
        remainingPaise: Long,
        currency: AppCurrency = AppCurrency.INR
    ): ValidationResult<Long> {
        if (remainingPaise <= 0L) {
            return ValidationResult.Invalid("This IOU is already fully paid")
        }
        val amountResult = validatePositiveAmount(input)
        if (amountResult is ValidationResult.Invalid) return amountResult
        val paise = (amountResult as ValidationResult.Valid).value
        if (paise > remainingPaise) {
            return ValidationResult.Invalid(
                "Payment exceeds remaining balance (${MoneyFormatter.format(remainingPaise, currency)})"
            )
        }
        return ValidationResult.Valid(paise)
    }
}
