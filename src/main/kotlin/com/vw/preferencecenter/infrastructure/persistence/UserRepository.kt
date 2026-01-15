package com.vw.preferencecenter.infrastructure.persistence

import com.vw.preferencecenter.domain.User
import com.vw.preferencecenter.infrastructure.persistence.entities.UserEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * Repository interface for User persistence operations.
 * This is a port in the hexagonal architecture - the application layer depends on this interface,
 * not on the JPA implementation.
 */
interface UserRepository {
    
    fun existsByEmail(email: String): Boolean
    
    fun findByEmail(email: String): UserEntity?
    
    fun findById(id: UUID): User?
    
    fun save(user: User): User
    
    fun delete(user: User)
}

/**
 * Implementation of UserRepository that converts between domain and persistence entities.
 */
@Repository
class UserRepositoryImpl(
    private val jpaRepository: UserJpaRepository
) : UserRepository {
    
    override fun existsByEmail(email: String): Boolean {
        return jpaRepository.existsByEmail(email)
    }
    
    override fun findByEmail(email: String): UserEntity? {
        return jpaRepository.findByEmail(email)
    }
    
    override fun findById(id: UUID): User? {
        return jpaRepository.findById(id).orElse(null)?.toDomain()
    }
    
    override fun save(user: User): User {
        val entity = UserEntity(id = user.id, email = user.email)
        val saved = jpaRepository.save(entity)
        return saved.toDomain()
    }
    
    override fun delete(user: User) {
        val entity = UserEntity(id = user.id, email = user.email)
        jpaRepository.delete(entity)
    }
}

/**
 * Spring Data JPA repository for UserEntity.
 * Internal to the persistence layer.
 */
interface UserJpaRepository : JpaRepository<UserEntity, UUID> {
    fun existsByEmail(email: String): Boolean
    fun findByEmail(email: String): UserEntity?
}

/**
 * Extension function to convert UserEntity to domain User.
 */
private fun UserEntity.toDomain(): User {
    return User(id = this.id, email = this.email)
}
