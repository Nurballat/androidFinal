package com.masterfixx.shebercrm.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateLeadUseCaseTest {
    private val validate = ValidateLeadUseCase()

    @Test
    fun `complete lead is valid`() {
        assertTrue(validate(newLead()).isValid)
    }

    @Test
    fun `blank required fields are reported`() {
        val result = validate(newLead(name = " ", phone = "", address = ""))
        assertFalse(result.isValid)
        assertEquals(FieldError.REQUIRED, result.name)
        assertEquals(FieldError.REQUIRED, result.phone)
        assertEquals(FieldError.REQUIRED, result.address)
    }

    @Test
    fun `phone needs 10 to 15 digits`() {
        assertEquals(FieldError.INVALID_PHONE, validate(newLead(phone = "123")).phone)
        assertEquals(FieldError.INVALID_PHONE, validate(newLead(phone = "1234567890123456")).phone)
        assertNull(validate(newLead(phone = "8 (701) 111-22-33")).phone)
    }

    @Test
    fun `phone with letters is invalid`() {
        assertEquals(FieldError.INVALID_PHONE, validate(newLead(phone = "+7 701 111 22 3a")).phone)
    }

    @Test
    fun `camera count must be in range`() {
        assertEquals(FieldError.OUT_OF_RANGE, validate(newLead(cameraCount = 0)).cameraCount)
        assertEquals(FieldError.OUT_OF_RANGE, validate(newLead(cameraCount = 65)).cameraCount)
        assertNull(validate(newLead(cameraCount = 64)).cameraCount)
    }
}
