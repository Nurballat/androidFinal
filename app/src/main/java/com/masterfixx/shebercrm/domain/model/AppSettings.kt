package com.masterfixx.shebercrm.domain.model

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class LeadSortOrder { NEWEST, NAME, STATUS }

/** User settings persisted between app launches. Pure Kotlin, no Android types. */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val sortOrder: LeadSortOrder = LeadSortOrder.NEWEST
)
