package com.vw.preferencecenter.domain

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

class UserTest {
    
    @Test
    fun `should create user with valid email`() {
        val user = User(email = "test@example.com")
        
        assertNotNull(user.id)
        assertEquals("test@example.com", user.email)
    }
    
    @Test
    fun `should throw exception for blank email`() {
        assertThrows<IllegalArgumentException> {
            User(email = "")
        }
    }
    
    @Test
    fun `should throw exception for invalid email format`() {
        assertThrows<IllegalArgumentException> {
            User(email = "invalid-email")
        }
    }
    
    @Test
    fun `should calculate empty consents when no events exist`() {
        val user = User(email = "test@example.com")
        val consents = user.calculateCurrentConsents(emptyList())
        
        assertTrue(consents.isEmpty())
    }
    
    @Test
    fun `should calculate current consents from single event`() {
        val user = User(email = "test@example.com")
        val userId = user.id
        
        val event = ConsentEvent(
            userId = userId,
            consents = listOf(
                Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = true)
            ),
            createdAt = Instant.now()
        )
        
        val consents = user.calculateCurrentConsents(listOf(event))
        
        assertEquals(1, consents.size)
        assertEquals(ConsentType.EMAIL_NOTIFICATIONS, consents[0].id)
        assertTrue(consents[0].enabled)
    }
    
    @Test
    fun `should apply events in chronological order`() {
        val user = User(email = "test@example.com")
        val userId = user.id
        val now = Instant.now()
        
        val event1 = ConsentEvent(
            userId = userId,
            consents = listOf(
                Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = true)
            ),
            createdAt = now
        )
        
        val event2 = ConsentEvent(
            userId = userId,
            consents = listOf(
                Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = false)
            ),
            createdAt = now.plusSeconds(10)
        )
        
        val consents = user.calculateCurrentConsents(listOf(event1, event2))
        
        assertEquals(1, consents.size)
        assertEquals(ConsentType.EMAIL_NOTIFICATIONS, consents[0].id)
        assertFalse(consents[0].enabled) // Later event overrides earlier one
    }
    
    @Test
    fun `should handle multiple consent types`() {
        val user = User(email = "test@example.com")
        val userId = user.id
        
        val event = ConsentEvent(
            userId = userId,
            consents = listOf(
                Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = true),
                Consent(ConsentType.SMS_NOTIFICATIONS, enabled = false)
            ),
            createdAt = Instant.now()
        )
        
        val consents = user.calculateCurrentConsents(listOf(event))
        
        assertEquals(2, consents.size)
        val emailConsent = consents.find { it.id == ConsentType.EMAIL_NOTIFICATIONS }
        val smsConsent = consents.find { it.id == ConsentType.SMS_NOTIFICATIONS }
        
        assertNotNull(emailConsent)
        assertTrue(emailConsent!!.enabled)
        
        assertNotNull(smsConsent)
        assertFalse(smsConsent!!.enabled)
    }
    
    @Test
    fun `should handle events out of order`() {
        val user = User(email = "test@example.com")
        val userId = user.id
        val now = Instant.now()
        
        // Create events out of order
        val event1 = ConsentEvent(
            userId = userId,
            consents = listOf(Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = true)),
            createdAt = now.plusSeconds(20)
        )
        
        val event2 = ConsentEvent(
            userId = userId,
            consents = listOf(Consent(ConsentType.EMAIL_NOTIFICATIONS, enabled = false)),
            createdAt = now.plusSeconds(10)
        )
        
        // Should still apply in chronological order
        val consents = user.calculateCurrentConsents(listOf(event1, event2))
        
        assertEquals(1, consents.size)
        assertTrue(consents[0].enabled) // Event1 (later) should win
    }
}
