package com.vw.preferencecenter.domain

import java.util.UUID

/**
 * Domain entity representing a user in the preference center.
 * The user's current consent state is calculated from events, not stored directly.
 */
data class User(
    val id: UUID = UUID.randomUUID(),
    val email: String
) {
    init {
        require(email.isNotBlank()) { "Email cannot be blank" }
        require(isValidEmail(email)) { "Email must be a valid email address" }
    }

    /**
     * Calculates the current consent state by applying events in chronological order.
     * This is a pure function that takes events and returns the current state.
     * 
     * Business rule: Events are applied in order of creation, with later events
     * overriding earlier ones for the same consent type.
     */
    fun calculateCurrentConsents(events: List<ConsentEvent>): List<Consent> {
        if (events.isEmpty()) {
            return emptyList()
        }

        // Sort events by creation time to ensure correct order
        val sortedEvents = events.sortedBy { it.createdAt }
        
        // Build a map of consent type to the latest enabled state
        val consentMap = mutableMapOf<ConsentType, Boolean>()
        
        sortedEvents.forEach { event ->
            event.consents.forEach { consent ->
                consentMap[consent.id] = consent.enabled
            }
        }
        
        // Convert map to list of Consent objects
        return consentMap.map { (type, enabled) ->
            Consent(type, enabled)
        }.sortedBy { it.id.name }
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
        return emailRegex.matches(email)
    }
}
