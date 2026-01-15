package com.vw.preferencecenter.application

import com.vw.preferencecenter.domain.Consent
import com.vw.preferencecenter.domain.ConsentEvent
import org.springframework.stereotype.Component

/**
 * Pure function to calculate current consent state from a list of events.
 * This function has no side effects and is easy to test and reason about.
 * 
 * Business rule: Events are applied in chronological order (by createdAt),
 * with later events overriding earlier ones for the same consent type.
 */
@Component
class ConsentCalculator {
    
    /**
     * Calculates the current consent state by applying events in order.
     * 
     * @param events List of consent events, will be sorted by creation time
     * @return List of current consent states, one per consent type
     */
    fun calculateCurrentConsents(events: List<ConsentEvent>): List<Consent> {
        if (events.isEmpty()) {
            return emptyList()
        }

        // Sort events by creation time to ensure correct order
        val sortedEvents = events.sortedBy { it.createdAt }
        
        // Build a map of consent type to the latest enabled state
        val consentMap = mutableMapOf<com.vw.preferencecenter.domain.ConsentType, Boolean>()
        
        sortedEvents.forEach { event ->
            event.consents.forEach { consent ->
                consentMap[consent.id] = consent.enabled
            }
        }
        
        // Convert map to list of Consent objects, sorted by consent type name
        return consentMap.map { (type, enabled) ->
            Consent(type, enabled)
        }.sortedBy { it.id.name }
    }
}
