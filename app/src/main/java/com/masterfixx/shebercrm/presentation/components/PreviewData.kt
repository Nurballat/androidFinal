package com.masterfixx.shebercrm.presentation.components

import com.masterfixx.shebercrm.domain.model.Lead
import com.masterfixx.shebercrm.domain.model.LeadStatus

private const val DAY_MS = 24 * 60 * 60 * 1000L

/** Sample data for @Preview functions only; the app itself reads leads from Firestore. */
internal val previewLeads: List<Lead> by lazy {
    val now = System.currentTimeMillis()
    listOf(
        Lead("1", "Алия Сатпаева", "+7 701 111 2233", "мкр. Самал-2, 15", "Квартира", 4, "IP (Hikvision)", "NVR", LeadStatus.NEW, now),
        Lead("2", "Бекзат Оспанов", "+7 701 222 3344", "ул. Абая, 44", "Офис", 8, "IP (Dahua)", "NVR", LeadStatus.IN_PROGRESS, now - DAY_MS,
            notes = "Позвонить за час до приезда"),
        Lead("3", "Гульнара Ахметова", "+7 701 333 4455", "мкр. Коктем, 8", "Частный дом", 6, "IP (Hikvision)", "NVR", LeadStatus.INSTALLED, now - 3 * DAY_MS),
        Lead("4", "Даурен Смагулов", "+7 701 444 5566", "ул. Достык, 120", "Магазин", 12, "IP (Dahua)", "DVR", LeadStatus.NEW, now - 5 * DAY_MS),
        Lead("5", "Ержан Тулеуов", "+7 701 555 6677", "мкр. Аксай-3, 22", "Квартира", 2, "Аналоговая", "DVR", LeadStatus.IN_PROGRESS, now - 8 * DAY_MS)
    )
}
