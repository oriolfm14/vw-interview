package com.vw.preferencecenter.infrastructure.web.dto

import com.vw.preferencecenter.domain.ConsentEvent
import java.time.Instant
import java.util.UUID

/**
 * DTO for consent event response.
 */
data class ConsentEventResponse(
    val id: UUID,
    val user: UserReference,
    val consents: List<ConsentResponse>,
    val createdAt: Instant
) {
    companion object {
        fun from(event: ConsentEvent): ConsentEventResponse {
            return ConsentEventResponse(
                id = event.id,
                user = UserReference(id = event.userId),
                consents = event.consents.map { ConsentResponse.from(it) },
                createdAt = event.createdAt
            )
        }
    }
}
