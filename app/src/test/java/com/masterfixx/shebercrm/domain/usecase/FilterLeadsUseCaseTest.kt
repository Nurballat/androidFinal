package com.masterfixx.shebercrm.domain.usecase

import com.masterfixx.shebercrm.domain.model.LeadSortOrder
import com.masterfixx.shebercrm.domain.model.LeadStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterLeadsUseCaseTest {
    private val filter = FilterLeadsUseCase()
    private val leads = listOf(
        lead("1", name = "Бекзат", status = LeadStatus.INSTALLED, createdAt = 100, address = "ул. Абая, 44"),
        lead("2", name = "алия", status = LeadStatus.NEW, createdAt = 300, address = "мкр. Самал-2"),
        lead("3", name = "Ержан", status = LeadStatus.IN_PROGRESS, createdAt = 200, address = "мкр. Аксай-3")
    )

    private fun ids(result: List<com.masterfixx.shebercrm.domain.model.Lead>) = result.map { it.id }

    @Test
    fun `empty filter returns all leads newest first`() {
        assertEquals(listOf("2", "3", "1"), ids(filter(leads, LeadFilter(), LeadSortOrder.NEWEST)))
    }

    @Test
    fun `search matches name or address ignoring case`() {
        assertEquals(listOf("2"), ids(filter(leads, LeadFilter(query = "АЛИЯ"), LeadSortOrder.NEWEST)))
        assertEquals(listOf("2", "3"), ids(filter(leads, LeadFilter(query = "мкр"), LeadSortOrder.NEWEST)))
    }

    @Test
    fun `status filter keeps only that status`() {
        assertEquals(listOf("3"), ids(filter(leads, LeadFilter(status = LeadStatus.IN_PROGRESS), LeadSortOrder.NEWEST)))
    }

    @Test
    fun `favorites filter keeps only favorite ids`() {
        val result = filter(leads, LeadFilter(favoritesOnly = true, favoriteIds = setOf("1", "3")), LeadSortOrder.NEWEST)
        assertEquals(listOf("3", "1"), ids(result))
    }

    @Test
    fun `sort by name ignores case`() {
        assertEquals(listOf("2", "1", "3"), ids(filter(leads, LeadFilter(), LeadSortOrder.NAME)))
    }

    @Test
    fun `sort by status follows workflow order`() {
        assertEquals(listOf("2", "3", "1"), ids(filter(leads, LeadFilter(), LeadSortOrder.STATUS)))
    }
}
