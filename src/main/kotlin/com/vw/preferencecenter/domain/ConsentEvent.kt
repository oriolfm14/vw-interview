package com.vw.preferencecenter.domain

import java.time.Instant
import java.util.UUID

/**
 * Domain entity representing a consent change event.
 * Immutable to maintain audit trail integrity.
 * Each event belongs to a single user and contains a list of consent changes.
 */
data class ConsentEvent(
    val id: UUID = UUID.randomUUID(),
    val userId: UUID,
    val consents: List<Consent>,
    val createdAt: Instant = Instant.now()
) {
    init {
        require(userId != null) { "User ID cannot be null" }
        require(consents.isNotEmpty()) { "Event must contain at least one consent" }
        require(consents.map { it.id }.distinct().size == consents.size) {
            "Event cannot contain duplicate consent types"
        }
    }
}
