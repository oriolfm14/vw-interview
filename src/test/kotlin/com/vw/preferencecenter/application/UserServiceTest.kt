package com.vw.preferencecenter.application

import com.vw.preferencecenter.domain.User
import com.vw.preferencecenter.infrastructure.persistence.ConsentEventRepository
import com.vw.preferencecenter.infrastructure.persistence.UserRepository
import com.vw.preferencecenter.infrastructure.persistence.entities.UserEntity
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class UserServiceTest {
    
    private lateinit var userRepository: UserRepository
    private lateinit var consentEventRepository: ConsentEventRepository
    private lateinit var consentCalculator: ConsentCalculator
    private lateinit var userService: UserService
    
    @BeforeEach
    fun setUp() {
        userRepository = mockk()
        consentEventRepository = mockk()
        consentCalculator = ConsentCalculator()
        userService = UserService(userRepository, consentEventRepository, consentCalculator)
    }
    
    @Test
    fun `should create user successfully`() {
        val email = "test@example.com"
        val user = User(email = email)
        
        every { userRepository.existsByEmail(email) } returns false
        every { userRepository.save(any()) } returns user
        every { consentEventRepository.findByUserIdOrderByCreatedAtAsc(user.id) } returns emptyList()
        
        val result = userService.createUser(email)
        
        assertEquals(email, result.email)
        verify { userRepository.existsByEmail(email) }
        verify { userRepository.save(any()) }
    }
    
    @Test
    fun `should throw exception when email already exists`() {
        val email = "existing@example.com"
        
        every { userRepository.existsByEmail(email) } returns true
        
        assertThrows(IllegalStateException::class.java) {
            userService.createUser(email)
        }
        
        verify { userRepository.existsByEmail(email) }
        verify(exactly = 0) { userRepository.save(any()) }
    }
    
    @Test
    fun `should get user by id with consents`() {
        val userId = UUID.randomUUID()
        val user = User(id = userId, email = "test@example.com")
        
        every { userRepository.findById(userId) } returns user
        every { consentEventRepository.findByUserIdOrderByCreatedAtAsc(userId) } returns emptyList()
        
        val result = userService.getUserById(userId)
        
        assertNotNull(result)
        assertEquals(userId, result!!.user.id)
        assertEquals("test@example.com", result.user.email)
        assertTrue(result.consents.isEmpty())
    }
    
    @Test
    fun `should return null for non-existent user`() {
        val userId = UUID.randomUUID()
        
        every { userRepository.findById(userId) } returns null
        
        val result = userService.getUserById(userId)
        
        assertNull(result)
    }
    
    @Test
    fun `should update user email`() {
        val userId = UUID.randomUUID()
        val user = User(id = userId, email = "old@example.com")
        val updatedUser = User(id = userId, email = "new@example.com")
        
        every { userRepository.findById(userId) } returns user
        every { userRepository.findByEmail("new@example.com") } returns null
        every { userRepository.save(any()) } returns updatedUser
        every { consentEventRepository.findByUserIdOrderByCreatedAtAsc(userId) } returns emptyList()
        
        val result = userService.updateUser(userId, "new@example.com")
        
        assertNotNull(result)
        assertEquals("new@example.com", result!!.email)
        verify { userRepository.save(any()) }
    }
    
    @Test
    fun `should throw exception when updating to existing email`() {
        val userId = UUID.randomUUID()
        val otherUserId = UUID.randomUUID()
        val user = User(id = userId, email = "old@example.com")
        val otherUserEntity = UserEntity(id = otherUserId, email = "taken@example.com")
        
        every { userRepository.findById(userId) } returns user
        every { userRepository.findByEmail("taken@example.com") } returns otherUserEntity
        
        assertThrows(IllegalStateException::class.java) {
            userService.updateUser(userId, "taken@example.com")
        }
    }
    
    @Test
    fun `should delete user`() {
        val userId = UUID.randomUUID()
        val user = User(id = userId, email = "test@example.com")
        
        every { userRepository.findById(userId) } returns user
        every { userRepository.delete(any()) } returns Unit
        
        val result = userService.deleteUser(userId)
        
        assertTrue(result)
        verify { userRepository.delete(user) }
    }
    
    @Test
    fun `should return false when deleting non-existent user`() {
        val userId = UUID.randomUUID()
        
        every { userRepository.findById(userId) } returns null
        
        val result = userService.deleteUser(userId)
        
        assertFalse(result)
        verify(exactly = 0) { userRepository.delete(any()) }
    }
}
