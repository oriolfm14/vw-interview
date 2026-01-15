package com.vw.preferencecenter.infrastructure.web

import com.vw.preferencecenter.application.ConsentEventService
import com.vw.preferencecenter.domain.Consent
import com.vw.preferencecenter.domain.ConsentType
import com.vw.preferencecenter.infrastructure.web.dto.ConsentEventRequest
import com.vw.preferencecenter.infrastructure.web.dto.ConsentEventResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

/**
 * REST controller for consent event operations.
 * Events can only be created and read (not updated or deleted) for audit purposes.
 */
@RestController
@RequestMapping("/api/consent-events")
class ConsentEventController(
    private val consentEventService: ConsentEventService
) {
    
    /**
     * Creates a new consent change event.
     * POST /api/consent-events
     */
    @PostMapping
    fun createEvent(@Valid @RequestBody request: ConsentEventRequest): ResponseEntity<ConsentEventResponse> {
        // Convert DTO consents to domain consents
        val consents = request.consents.map { consentRequest ->
            val consentType = ConsentType.fromString(consentRequest.id)
                ?: throw IllegalArgumentException("Invalid consent type: ${consentRequest.id}. Must be 'email_notifications' or 'sms_notifications'")
            Consent(consentType, consentRequest.enabled)
        }
        
        val event = consentEventService.createEvent(request.user.id, consents)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ConsentEventResponse.from(event))
    }
    
    /**
     * Retrieves all consent events for a user.
     * GET /api/consent-events?userId={id}
     */
    @GetMapping
    fun getEventsByUserId(@RequestParam userId: UUID): ResponseEntity<List<ConsentEventResponse>> {
        val events = consentEventService.getEventsByUserId(userId)
        return ResponseEntity.ok(events.map { ConsentEventResponse.from(it) })
    }
    
    /**
     * Retrieves a consent event by ID.
     * GET /api/consent-events/{id}
     */
    @GetMapping("/{id}")
    fun getEvent(@PathVariable id: UUID): ResponseEntity<ConsentEventResponse> {
        val event = consentEventService.getEventById(id)
            ?: return ResponseEntity.notFound().build()
        
        return ResponseEntity.ok(ConsentEventResponse.from(event))
    }
}
