package com.vw.preferencecenter.infrastructure.messaging

import com.vw.preferencecenter.domain.Consent
import com.vw.preferencecenter.domain.ConsentEvent
import com.vw.preferencecenter.domain.ConsentType
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.context.ApplicationEventPublisher
import java.util.UUID

class ConsentEventPublisherTest {

    @Test
    fun `publishes consent event message`() {
        val eventPublisher = mockk<ApplicationEventPublisher>(relaxed = true)

        val publisher = ConsentEventPublisher(eventPublisher)
        val event = ConsentEvent(
            userId = UUID.randomUUID(),
            consents = listOf(Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = true))
        )

        publisher.publishEvent(event)

        val publishedEvent = slot<Any>()
        verify(exactly = 1) { eventPublisher.publishEvent(capture(publishedEvent)) }
        val published = publishedEvent.captured as? ConsentEventPublishedEvent
        assertNotNull(published)
        assertEquals(event.id, published!!.message.eventId)
        assertEquals(event.userId, published.message.userId)
    }
}
