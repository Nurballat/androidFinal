package com.masterfixx.shebercrm.domain.usecase

import com.masterfixx.shebercrm.domain.model.AuthError
import com.masterfixx.shebercrm.domain.model.AuthException
import com.masterfixx.shebercrm.domain.model.LeadStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class LeadUseCasesTest {
    private val repository = FakeLeadRepository()
    private val analytics = FakeAnalytics()

    @Test
    fun `create trims fields, saves and logs event`() = runTest {
        CreateLeadUseCase(repository, ValidateLeadUseCase(), analytics)(newLead(name = "  Алия  "))
        assertEquals("Алия", repository.added.single().name)
        assertEquals(listOf("lead_created"), analytics.events)
    }

    @Test
    fun `create rejects invalid lead without saving`() = runTest {
        try {
            CreateLeadUseCase(repository, ValidateLeadUseCase(), analytics)(newLead(phone = "1"))
            fail("Expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) {
            assertTrue(repository.added.isEmpty())
            assertTrue(analytics.events.isEmpty())
        }
    }

    @Test
    fun `update status changes the lead`() = runTest {
        repository.leads.value = listOf(lead("1"))
        UpdateLeadStatusUseCase(repository, analytics)("1", LeadStatus.INSTALLED)
        assertEquals(LeadStatus.INSTALLED, repository.leads.value.single().status)
        assertEquals(listOf("lead_status_changed"), analytics.events)
    }

    @Test
    fun `delete removes the lead`() = runTest {
        val target = lead("1")
        repository.leads.value = listOf(target, lead("2"))
        DeleteLeadUseCase(repository, analytics)(target)
        assertEquals(listOf("2"), repository.leads.value.map { it.id })
    }

    @Test
    fun `authenticate with blank fields fails before calling repository`() = runTest {
        val auth = FakeAuthRepository()
        try {
            AuthenticateUseCase(auth, analytics)(" ", "secret", createAccount = false)
            fail("Expected AuthException")
        } catch (e: AuthException) {
            assertEquals(AuthError.EMPTY_FIELDS, e.error)
            assertTrue(auth.calls.isEmpty())
        }
    }

    @Test
    fun `authenticate picks sign up or sign in and trims email`() = runTest {
        val auth = FakeAuthRepository()
        val authenticate = AuthenticateUseCase(auth, analytics)
        authenticate(" a@b.kz ", "secret", createAccount = true)
        authenticate("a@b.kz", "secret", createAccount = false)
        assertEquals(listOf("signUp:a@b.kz", "signIn:a@b.kz"), auth.calls)
    }
}
