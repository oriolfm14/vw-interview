package com.vw.preferencecenter.application

import com.vw.preferencecenter.domain.Consent
import com.vw.preferencecenter.domain.ConsentEvent
import com.vw.preferencecenter.domain.ConsentType
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class ConsentCalculatorTest {
    
    private val consentCalculator = ConsentCalculator()
    
    @Test
    fun `should return empty list for no events`() {
        val consents = consentCalculator.calculateCurrentConsents(emptyList())
        assertTrue(consents.isEmpty())
    }
    
    @Test
    fun `should calculate consents from single event`() {
        val userId = UUID.randomUUID()
        val event = ConsentEvent(
            userId = userId,
            consents = listOf(
                Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = true)
            ),
            createdAt = Instant.now()
        )
        
        val consents = consentCalculator.calculateCurrentConsents(listOf(event))
        
        assertEquals(1, consents.size)
        assertEquals(ConsentType.EMAIL_NOTIFICATIONS, consents[0].id)
        assertTrue(consents[0].enabled)
    }
    
    @Test
    fun `should apply later events over earlier ones`() {
        val userId = UUID.randomUUID()
        val now = Instant.now()
        
        val event1 = ConsentEvent(
            userId = userId,
            consents = listOf(Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = true)),
            createdAt = now
        )
        
        val event2 = ConsentEvent(
            userId = userId,
            consents = listOf(Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = false)),
            createdAt = now.plusSeconds(10)
        )
        
        val consents = consentCalculator.calculateCurrentConsents(listOf(event1, event2))
        
        assertEquals(1, consents.size)
        assertFalse(consents[0].enabled) // Later event overrides
    }
    
    @Test
    fun `should handle multiple consent types across events`() {
        val userId = UUID.randomUUID()
        val now = Instant.now()
        
        val event1 = ConsentEvent(
            userId = userId,
            consents = listOf(Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = true)),
            createdAt = now
        )
        
        val event2 = ConsentEvent(
            userId = userId,
            consents = listOf(Consent(ConsentType.SMS_NOTIFICATIONS, enabled = true)),
            createdAt = now.plusSeconds(10)
        )
        
        val consents = consentCalculator.calculateCurrentConsents(listOf(event1, event2))
        
        assertEquals(2, consents.size)
        val emailConsent = consents.find { it.id == ConsentType.EMAIL_NOTIFICATIONS }
        val smsConsent = consents.find { it.id == ConsentType.SMS_NOTIFICATIONS }
        
        assertNotNull(emailConsent)
        assertTrue(emailConsent!!.enabled)
        
        assertNotNull(smsConsent)
        assertTrue(smsConsent!!.enabled)
    }
    
    @Test
    fun `should sort events by creation time`() {
        val userId = UUID.randomUUID()
        val now = Instant.now()
        
        // Events provided out of order
        val event1 = ConsentEvent(
            userId = userId,
            consents = listOf(Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = true)),
            createdAt = now.plusSeconds(30)
        )
        
        val event2 = ConsentEvent(
            userId = userId,
            consents = listOf(Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = false)),
            createdAt = now.plusSeconds(10)
        )
        
        val event3 = ConsentEvent(
            userId = userId,
            consents = listOf(Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = true)),
            createdAt = now.plusSeconds(20)
        )
        
        // Should apply in order: event2 (10s), event3 (20s), event1 (30s)
        // Final state should be from event1 (latest)
        val consents = consentCalculator.calculateCurrentConsents(listOf(event1, event2, event3))
        
        assertEquals(1, consents.size)
        assertTrue(consents[0].enabled) // From event1 (latest)
    }
}
