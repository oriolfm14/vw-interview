package com.vw.preferencecenter.infrastructure.persistence.entities

import jakarta.persistence.*
import java.util.UUID

/**
 * JPA entity for User persistence.
 * Separated from domain entity to maintain hexagonal architecture boundaries.
 */
@Entity
@Table(name = "users", uniqueConstraints = [UniqueConstraint(columnNames = ["email"])])
data class UserEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID = UUID.randomUUID(),
    
    @Column(nullable = false, unique = true)
    val email: String
)
