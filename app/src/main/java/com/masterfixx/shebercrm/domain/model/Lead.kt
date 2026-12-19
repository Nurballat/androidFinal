package com.masterfixx.shebercrm.domain.model

/**
 * A CCTV installation request. Pure Kotlin: no Android or Firebase types, so the domain
 * layer and its use cases can be unit-tested on the JVM.
 */
data class Lead(
    val id: String,
    val name: String,
    val phone: String,
    val address: String,
    val objectType: String,
    val cameraCount: Int,
    val cameraType: String,
    val recorder: String,
    val status: LeadStatus,
    /** Creation time, epoch milliseconds. The UI formats it ("Сегодня", "12 декабря"). */
    val createdAtMillis: Long,
    val notes: String = "",
    /** Absolute path of the site photo stored on this device, or null when there is none. */
    val photoPath: String? = null
)

enum class LeadStatus { NEW, IN_PROGRESS, INSTALLED }

/** Data the user enters on the "new lead" form; the repository assigns id and time. */
data class NewLead(
    val name: String,
    val phone: String,
    val address: String,
    val objectType: String,
    val cameraCount: Int,
    val cameraType: String,
    val recorder: String,
    val notes: String = "",
    /** JPEG bytes of the site photo taken with the camera. */
    val photoJpeg: ByteArray? = null
) {
    // ByteArray compares by identity; compare the photo by content instead.
    override fun equals(other: Any?): Boolean =
        other is NewLead && fields() == other.fields() && photoJpeg.contentEquals(other.photoJpeg)

    override fun hashCode(): Int = 31 * fields().hashCode() + photoJpeg.contentHashCode()

    private fun fields() = listOf(name, phone, address, objectType, cameraCount, cameraType, recorder, notes)
}

/** Choices offered on the form. Stored as-is in Firestore. */
object LeadOptions {
    val objectTypes = listOf("Частный дом", "Квартира", "Офис", "Магазин", "Склад")
    val cameraTypes = listOf("IP (Hikvision)", "IP (Dahua)", "Аналоговая")
    val recorderTypes = listOf("NVR", "DVR", "Без регистратора (облако)")
    val cameraCountRange = 1..64
}
