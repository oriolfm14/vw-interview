package com.vw.preferencecenter.infrastructure.web

import com.vw.preferencecenter.application.UserService
import com.vw.preferencecenter.infrastructure.web.dto.UserRequest
import com.vw.preferencecenter.infrastructure.web.dto.UserResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

/**
 * REST controller for user operations.
 */
@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService
) {
    
    /**
     * Creates a new user.
     * POST /api/users
     */
    @PostMapping
    fun createUser(@Valid @RequestBody request: UserRequest): ResponseEntity<UserResponse> {
        val user = userService.createUser(request.email)
        val userWithConsents = userService.getUserById(user.id)
            ?: throw IllegalStateException("Failed to retrieve created user")
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(UserResponse.from(userWithConsents))
    }
    
    /**
     * Retrieves a user by ID with current consent state.
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    fun getUser(@PathVariable id: UUID): ResponseEntity<UserResponse> {
        val userWithConsents = userService.getUserById(id)
            ?: return ResponseEntity.notFound().build()
        
        return ResponseEntity.ok(UserResponse.from(userWithConsents))
    }
    
    /**
     * Updates a user's email.
     * PUT /api/users/{id}
     */
    @PutMapping("/{id}")
    fun updateUser(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UserRequest
    ): ResponseEntity<UserResponse> {
        val updatedUser = userService.updateUser(id, request.email)
            ?: return ResponseEntity.notFound().build()
        
        val userWithConsents = userService.getUserById(updatedUser.id)
            ?: throw IllegalStateException("Failed to retrieve updated user")
        
        return ResponseEntity.ok(UserResponse.from(userWithConsents))
    }
    
    /**
     * Deletes a user.
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    fun deleteUser(@PathVariable id: UUID): ResponseEntity<Void> {
        val deleted = userService.deleteUser(id)
        return if (deleted) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
