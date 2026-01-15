package com.vw.preferencecenter.infrastructure.messaging

import com.vw.preferencecenter.domain.ConsentEvent
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component

/**
 * Publishes consent events asynchronously for the audit system.
 * Uses Spring's ApplicationEventPublisher which can be easily swapped
 * for Kafka, RabbitMQ, or other message brokers in production.
 */
@Component
class ConsentEventPublisher(
    private val eventPublisher: ApplicationEventPublisher
) {
    
    private val logger = LoggerFactory.getLogger(ConsentEventPublisher::class.java)
    
    /**
     * Publishes a consent event asynchronously.
     * This method is non-blocking and returns immediately.
     * The actual publishing happens in a separate thread.
     */
    @Async
    fun publishEvent(event: ConsentEvent) {
        try {
            val message = ConsentEventMessage.from(event)
            eventPublisher.publishEvent(ConsentEventPublishedEvent(message))
            logger.info("Published consent event: eventId={}, userId={}", event.id, event.userId)
        } catch (e: Exception) {
            logger.error("Failed to publish consent event: eventId={}, userId={}", event.id, event.userId, e)
            // In a production system, we might want to retry or store in a dead letter queue
            // For this interview task, we log the error and continue
        }
    }
}

/**
 * Spring application event representing a published consent event.
 * This can be listened to by other components or external systems.
 */
data class ConsentEventPublishedEvent(
    val message: ConsentEventMessage
)
