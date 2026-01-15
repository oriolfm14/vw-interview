package com.vw.preferencecenter.infrastructure.web

import com.fasterxml.jackson.databind.ObjectMapper
import com.vw.preferencecenter.infrastructure.persistence.UserRepository
import com.vw.preferencecenter.infrastructure.web.dto.ConsentEventRequest
import com.vw.preferencecenter.infrastructure.web.dto.ConsentRequest
import com.vw.preferencecenter.infrastructure.web.dto.UserReference
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
class ConsentEventControllerTest {
    
    @Autowired
    private lateinit var mockMvc: MockMvc
    
    @Autowired
    private lateinit var objectMapper: ObjectMapper
    
    @Autowired
    private lateinit var userRepository: UserRepository
    
    @Test
    fun `should return 422 for invalid consent type`() {
        // First create a user
        val userRequest = com.vw.preferencecenter.infrastructure.web.dto.UserRequest(email = "test@example.com")
        val userResponse = mockMvc.perform(
            post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRequest))
        ).andReturn()
        
        val userId = objectMapper.readTree(userResponse.response.contentAsString).get("id").asText()
        
        // Try to create event with invalid consent type
        val eventRequest = ConsentEventRequest(
            user = UserReference(id = UUID.fromString(userId)),
            consents = listOf(ConsentRequest(id = "invalid_consent", enabled = true))
        )
        
        mockMvc.perform(
            post("/api/consent-events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventRequest))
        )
            .andExpect(status().isUnprocessableEntity)
    }
    
    @Test
    fun `should create consent event successfully`() {
        // First create a user
        val userRequest = com.vw.preferencecenter.infrastructure.web.dto.UserRequest(email = "test2@example.com")
        val userResponse = mockMvc.perform(
            post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRequest))
        ).andReturn()
        
        val userId = objectMapper.readTree(userResponse.response.contentAsString).get("id").asText()
        
        // Create consent event
        val eventRequest = ConsentEventRequest(
            user = UserReference(id = UUID.fromString(userId)),
            consents = listOf(
                ConsentRequest(id = "email_notifications", enabled = true)
            )
        )
        
        mockMvc.perform(
            post("/api/consent-events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventRequest))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.consents[0].id").value("email_notifications"))
            .andExpect(jsonPath("$.consents[0].enabled").value(true))
    }
}
