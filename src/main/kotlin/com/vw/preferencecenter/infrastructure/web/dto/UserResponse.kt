package com.vw.preferencecenter.infrastructure.web.dto

import com.vw.preferencecenter.domain.Consent
import java.util.UUID

/**
 * DTO for user response with current consent state.
 */
data class UserResponse(
    val id: UUID,
    val email: String,
    val consents: List<ConsentResponse>
) {
    companion object {
        fun from(user: com.vw.preferencecenter.application.UserService.UserWithConsents): UserResponse {
            return UserResponse(
                id = user.user.id,
                email = user.user.email,
                consents = user.consents.map { ConsentResponse.from(it) }
            )
        }
    }
}

/**
 * DTO for consent in responses.
 */
data class ConsentResponse(
    val id: String,
    val enabled: Boolean
) {
    companion object {
        fun from(consent: Consent): ConsentResponse {
            return ConsentResponse(
                id = consent.id.value,
                enabled = consent.enabled
            )
        }
    }
}
