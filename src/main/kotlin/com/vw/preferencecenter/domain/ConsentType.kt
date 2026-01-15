package com.vw.preferencecenter.domain

/**
 * Enum representing the types of consent available in the system.
 * These are the only valid consent IDs that can be used.
 */
enum class ConsentType(val value: String) {
    EMAIL_NOTIFICATIONS("email_notifications"),
    SMS_NOTIFICATIONS("sms_notifications");

    companion object {
        fun fromString(value: String): ConsentType? {
            return values().find { it.value == value }
        }
    }
}
