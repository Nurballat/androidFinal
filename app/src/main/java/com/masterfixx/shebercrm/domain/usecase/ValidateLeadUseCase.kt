package com.masterfixx.shebercrm.domain.usecase

import com.masterfixx.shebercrm.domain.model.LeadOptions
import com.masterfixx.shebercrm.domain.model.NewLead

enum class FieldError { REQUIRED, INVALID_PHONE, OUT_OF_RANGE }

/** Error per field; all null means the lead can be saved. */
data class LeadValidation(
    val name: FieldError? = null,
    val phone: FieldError? = null,
    val address: FieldError? = null,
    val cameraCount: FieldError? = null
) {
    val isValid: Boolean get() = listOf(name, phone, address, cameraCount).all { it == null }
}

/** Business rules for a new lead. The phone must contain 10 to 15 digits; spaces, "+", "(", ")" and "-" are allowed. */
class ValidateLeadUseCase {
    operator fun invoke(lead: NewLead): LeadValidation = LeadValidation(
        name = if (lead.name.isBlank()) FieldError.REQUIRED else null,
        phone = when {
            lead.phone.isBlank() -> FieldError.REQUIRED
            lead.phone.any { !it.isDigit() && it !in PHONE_SYMBOLS } -> FieldError.INVALID_PHONE
            lead.phone.count { it.isDigit() } !in PHONE_DIGITS -> FieldError.INVALID_PHONE
            else -> null
        },
        address = if (lead.address.isBlank()) FieldError.REQUIRED else null,
        cameraCount = if (lead.cameraCount !in LeadOptions.cameraCountRange) FieldError.OUT_OF_RANGE else null
    )

    companion object {
        const val PHONE_SYMBOLS = "+ ()-"
        val PHONE_DIGITS = 10..15
    }
}
