package com.vw.preferencecenter.infrastructure.web.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import java.util.UUID

/**
 * DTO for creating a consent event.
 */
data class ConsentEventRequest(
    @field:NotNull(message = "User is required")
    @field:Valid
    val user: UserReference,
    
    @field:NotEmpty(message = "At least one consent is required")
    @field:Valid
    val consents: List<ConsentRequest>
)

/**
 * DTO for user reference in event requests.
 */
data class UserReference(
    @field:NotNull(message = "User ID is required")
    val id: UUID
)

/**
 * DTO for consent in event requests.
 */
data class ConsentRequest(
    @field:NotNull(message = "Consent ID is required")
    val id: String,
    
    @field:NotNull(message = "Enabled flag is required")
    val enabled: Boolean
)
