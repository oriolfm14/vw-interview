package com.vw.preferencecenter.infrastructure.persistence.entities

import com.vw.preferencecenter.domain.Consent
import com.vw.preferencecenter.domain.ConsentType
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * JPA entity for ConsentEvent persistence.
 * Uses @ElementCollection to store the list of consents as embedded objects.
 */
@Entity
@Table(name = "consent_events", indexes = [
    Index(name = "idx_user_id", columnList = "user_id"),
    Index(name = "idx_created_at", columnList = "created_at")
])
data class ConsentEventEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID = UUID.randomUUID(),
    
    @Column(name = "user_id", nullable = false)
    val userId: UUID,
    
    @ElementCollection
    @CollectionTable(name = "consent_event_items", joinColumns = [JoinColumn(name = "event_id")])
    @Column(name = "consent")
    val consents: List<ConsentEmbeddable>,
    
    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now()
)

/**
 * Embeddable class to store individual consent items within an event.
 */
@Embeddable
data class ConsentEmbeddable(
    @Column(name = "consent_type", nullable = false)
    @Enumerated(EnumType.STRING)
    val consentType: ConsentType,
    
    @Column(name = "enabled", nullable = false)
    val enabled: Boolean
) {
    // Default constructor for JPA
    constructor() : this(ConsentType.EMAIL_NOTIFICATIONS, false)
    
    fun toDomain(): Consent {
        return Consent(id = consentType, enabled = enabled)
    }
    
    companion object {
        fun fromDomain(consent: Consent): ConsentEmbeddable {
            return ConsentEmbeddable(consent.id, consent.enabled)
        }
    }
}
