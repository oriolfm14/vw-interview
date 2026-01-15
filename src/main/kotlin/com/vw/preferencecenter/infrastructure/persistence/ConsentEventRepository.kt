package com.vw.preferencecenter.infrastructure.persistence

import com.vw.preferencecenter.domain.ConsentEvent
import com.vw.preferencecenter.infrastructure.persistence.entities.ConsentEventEntity
import com.vw.preferencecenter.infrastructure.persistence.entities.ConsentEmbeddable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * Repository interface for ConsentEvent persistence operations.
 * This is a port in the hexagonal architecture.
 */
@Repository
interface ConsentEventRepository {
    
    fun save(event: ConsentEvent): ConsentEvent
    
    fun findById(eventId: UUID): ConsentEvent?
    
    fun findByUserIdOrderByCreatedAtAsc(userId: UUID): List<ConsentEvent>
}

/**
 * Implementation of ConsentEventRepository that converts between domain and persistence entities.
 */
@Repository
class ConsentEventRepositoryImpl(
    private val jpaRepository: ConsentEventJpaRepository
) : ConsentEventRepository {
    
    override fun save(event: ConsentEvent): ConsentEvent {
        val entity = event.toEntity()
        val saved = jpaRepository.save(entity)
        return saved.toDomain()
    }
    
    override fun findById(eventId: UUID): ConsentEvent? {
        return jpaRepository.findById(eventId).orElse(null)?.toDomain()
    }
    
    override fun findByUserIdOrderByCreatedAtAsc(userId: UUID): List<ConsentEvent> {
        return jpaRepository.findByUserIdOrderByCreatedAtAsc(userId).map { it.toDomain() }
    }
}

/**
 * Spring Data JPA repository for ConsentEventEntity.
 * Internal to the persistence layer.
 */
interface ConsentEventJpaRepository : JpaRepository<ConsentEventEntity, UUID> {
    fun findByUserIdOrderByCreatedAtAsc(userId: UUID): List<ConsentEventEntity>
}

/**
 * Extension functions to convert between domain and persistence entities.
 */
private fun ConsentEvent.toEntity(): ConsentEventEntity {
    return ConsentEventEntity(
        id = this.id,
        userId = this.userId,
        consents = this.consents.map { ConsentEmbeddable.fromDomain(it) },
        createdAt = this.createdAt
    )
}

private fun ConsentEventEntity.toDomain(): ConsentEvent {
    return ConsentEvent(
        id = id,
        userId = userId,
        consents = consents.map { it.toDomain() },
        createdAt = createdAt
    )
}
