package com.masterfixx.shebercrm.domain.usecase

import com.masterfixx.shebercrm.domain.model.Lead
import com.masterfixx.shebercrm.domain.model.LeadSortOrder
import com.masterfixx.shebercrm.domain.model.LeadStatus

/** What the user selected above the list. An empty filter shows every lead. */
data class LeadFilter(
    val query: String = "",
    val status: LeadStatus? = null,
    val favoritesOnly: Boolean = false,
    val favoriteIds: Set<String> = emptySet()
) {
    val isActive: Boolean get() = query.isNotBlank() || status != null || favoritesOnly
}

/**
 * Applies search, status/favorite filters and the sort order chosen in Settings.
 * Pure function: no I/O, so it is covered by plain JVM unit tests.
 */
class FilterLeadsUseCase {
    operator fun invoke(leads: List<Lead>, filter: LeadFilter, sortOrder: LeadSortOrder): List<Lead> {
        val query = filter.query.trim()
        return leads
            .filter { lead ->
                (filter.status == null || lead.status == filter.status) &&
                    (!filter.favoritesOnly || lead.id in filter.favoriteIds) &&
                    (query.isEmpty() || lead.name.contains(query, ignoreCase = true) ||
                        lead.address.contains(query, ignoreCase = true) || lead.phone.contains(query))
            }
            .sortedWith(sortOrder.comparator())
    }

    private fun LeadSortOrder.comparator(): Comparator<Lead> = when (this) {
        LeadSortOrder.NEWEST -> compareByDescending { it.createdAtMillis }
        LeadSortOrder.NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
        // Within one status, newest first.
        LeadSortOrder.STATUS -> compareBy<Lead> { it.status.ordinal }.thenByDescending { it.createdAtMillis }
    }
}
