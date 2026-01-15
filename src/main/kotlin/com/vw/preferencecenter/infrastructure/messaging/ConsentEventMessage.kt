package com.vw.preferencecenter.infrastructure.messaging

import com.vw.preferencecenter.domain.ConsentEvent
import java.time.Instant
import java.util.UUID

/**
 * Message format for publishing consent events to external audit system.
 * This is the contract between our application (producer) and the audit system (consumer).
 */
data class ConsentEventMessage(
    val eventId: UUID,
    val userId: UUID,
    val consents: List<ConsentMessage>,
    val createdAt: Instant
) {
    companion object {
        fun from(event: ConsentEvent): ConsentEventMessage {
            return ConsentEventMessage(
                eventId = event.id,
                userId = event.userId,
                consents = event.consents.map { consent ->
                    ConsentMessage(
                        id = consent.id.value,
                        enabled = consent.enabled
                    )
                },
                createdAt = event.createdAt
            )
        }
    }
}

/**
 * Consent information in the message format.
 */
data class ConsentMessage(
    val id: String,
    val enabled: Boolean
)
