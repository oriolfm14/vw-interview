package com.vw.preferencecenter.application

import com.vw.preferencecenter.domain.User
import com.vw.preferencecenter.domain.ConsentEvent
import org.springframework.stereotype.Service
import java.util.UUID

/**
 * Application service for user operations.
 * Orchestrates domain logic and coordinates with infrastructure layer.
 */
@Service
class UserService(
    private val userRepository: com.vw.preferencecenter.infrastructure.persistence.UserRepository,
    private val consentEventRepository: com.vw.preferencecenter.infrastructure.persistence.ConsentEventRepository,
    private val consentCalculator: ConsentCalculator
) {
    
    /**
     * Creates a new user.
     * 
     * @param email User's email address (must be unique and valid)
     * @return Created user domain entity
     * @throws IllegalArgumentException if email is invalid
     * @throws IllegalStateException if email already exists
     */
    fun createUser(email: String): User {
        // Check if user already exists
        if (userRepository.existsByEmail(email)) {
            throw IllegalStateException("User with email $email already exists")
        }
        
        val user = User(email = email)
        return userRepository.save(user)
    }
    
    /**
     * Retrieves a user by ID with their current consent state calculated from events.
     * 
     * @param id User ID
     * @return User with current consents, or null if not found
     */
    fun getUserById(id: UUID): UserWithConsents? {
        val user = userRepository.findById(id) ?: return null
        val events = consentEventRepository.findByUserIdOrderByCreatedAtAsc(id)
        val currentConsents = consentCalculator.calculateCurrentConsents(events)
        
        return UserWithConsents(user, currentConsents)
    }
    
    /**
     * Updates a user's email.
     * 
     * @param id User ID
     * @param email New email address
     * @return Updated user, or null if not found
     * @throws IllegalStateException if email already exists
     */
    fun updateUser(id: UUID, email: String): User? {
        val user = userRepository.findById(id) ?: return null
        
        // Check if email is already taken by another user
        val existingUserEntity = userRepository.findByEmail(email)
        if (existingUserEntity != null && existingUserEntity.id != id) {
            throw IllegalStateException("Email $email is already taken by another user")
        }
        
        val updatedUser = user.copy(email = email)
        return userRepository.save(updatedUser)
    }
    
    /**
     * Deletes a user.
     * 
     * @param id User ID
     * @return true if user was deleted, false if not found
     */
    fun deleteUser(id: UUID): Boolean {
        val user = userRepository.findById(id) ?: return false
        userRepository.delete(user)
        return true
    }
    
    /**
     * Data class to represent a user with their current consent state.
     */
    data class UserWithConsents(
        val user: User,
        val consents: List<com.vw.preferencecenter.domain.Consent>
    )
}
