package com.vw.preferencecenter.application

import com.vw.preferencecenter.domain.ConsentEvent
import com.vw.preferencecenter.domain.Consent
import com.vw.preferencecenter.domain.ConsentType
import com.vw.preferencecenter.infrastructure.messaging.ConsentEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * Application service for consent event operations.
 * Handles event creation and retrieval, and publishes events asynchronously.
 */
@Service
class ConsentEventService(
    private val consentEventRepository: com.vw.preferencecenter.infrastructure.persistence.ConsentEventRepository,
    private val userRepository: com.vw.preferencecenter.infrastructure.persistence.UserRepository,
    private val eventPublisher: ConsentEventPublisher
) {
    
    /**
     * Creates a new consent change event.
     * Events are immutable and cannot be updated or deleted (audit requirement).
     * 
     * @param userId User ID
     * @param consents List of consent changes
     * @return Created consent event
     * @throws IllegalArgumentException if user doesn't exist or consents are invalid
     */
    @Transactional
    fun createEvent(userId: UUID, consents: List<Consent>): ConsentEvent {
        // Validate user exists
        val user = userRepository.findById(userId)
            ?: throw IllegalArgumentException("User with ID $userId not found")
        
        // Validate consent types
        consents.forEach { consent ->
            if (consent.id !in ConsentType.values()) {
                throw IllegalArgumentException("Invalid consent type: ${consent.id}")
            }
        }
        
        // Create and save event
        val event = ConsentEvent(
            userId = userId,
            consents = consents
        )
        
        val savedEvent = consentEventRepository.save(event)
        
        // Publish event asynchronously for audit system
        eventPublisher.publishEvent(savedEvent)
        
        return savedEvent
    }
    
    /**
     * Retrieves all consent events for a user, ordered by creation time.
     * 
     * @param userId User ID
     * @return List of consent events in chronological order
     */
    fun getEventsByUserId(userId: UUID): List<ConsentEvent> {
        return consentEventRepository.findByUserIdOrderByCreatedAtAsc(userId)
    }
    
    /**
     * Retrieves a consent event by ID.
     * 
     * @param eventId Event ID
     * @return Consent event, or null if not found
     */
    fun getEventById(eventId: UUID): ConsentEvent? {
        return consentEventRepository.findById(eventId)
    }
}
