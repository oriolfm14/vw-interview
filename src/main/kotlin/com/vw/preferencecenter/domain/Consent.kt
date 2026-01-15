package com.vw.preferencecenter.domain

/**
 * Value object representing a single consent preference.
 * Immutable to ensure thread-safety and predictability.
 */
data class Consent(
    val id: ConsentType,
    val enabled: Boolean
) {
    init {
        require(id != null) { "Consent ID cannot be null" }
    }
}
