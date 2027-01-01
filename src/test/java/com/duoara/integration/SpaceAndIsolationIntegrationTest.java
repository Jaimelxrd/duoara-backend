package com.duoara.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SpaceAndIsolationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldEnforceSpaceIsolationAndInvitationLifecycle() throws Exception {
        String aliceEmail = "alice-" + UUID.randomUUID() + "@duoara.test";
        String bobEmail = "bob-" + UUID.randomUUID() + "@duoara.test";
        String eveEmail = "eve-" + UUID.randomUUID() + "@duoara.test";

        AuthUser alice = register("Alice", aliceEmail);
        AuthUser bob = register("Bob", bobEmail);
        AuthUser eve = register("Eve", eveEmail);

        // Alice creates a private space
        MvcResult spaceResult = mockMvc.perform(post("/api/v1/spaces")
                        .header("Authorization", "Bearer " + alice.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Our Private Space",
                                "description", "Just for two"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(alice.userId()))
                .andReturn();

        String spaceId = objectMapper.readTree(spaceResult.getResponse().getContentAsString()).get("id").asText();

        // Owner invites Bob
        MvcResult inviteResult = mockMvc.perform(post("/api/v1/spaces/" + spaceId + "/invitations")
                        .header("Authorization", "Bearer " + alice.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", bobEmail,
                                "expiresInHours", 48
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String inviteToken = objectMapper.readTree(inviteResult.getResponse().getContentAsString()).get("token").asText();

        // Eve cannot accept Bob's invitation
        mockMvc.perform(post("/api/v1/invitations/" + inviteToken + "/accept")
                        .header("Authorization", "Bearer " + eve.accessToken()))
                .andExpect(status().isForbidden());

        // Eve cannot access Alice's space (RF15)
        mockMvc.perform(get("/api/v1/spaces/" + spaceId)
                        .header("Authorization", "Bearer " + eve.accessToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/spaces/" + spaceId + "/members")
                        .header("Authorization", "Bearer " + eve.accessToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/spaces/" + spaceId)
                        .header("Authorization", "Bearer " + eve.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Hacked"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/spaces/" + spaceId)
                        .header("Authorization", "Bearer " + eve.accessToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/spaces/" + spaceId + "/media")
                        .header("Authorization", "Bearer " + eve.accessToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/spaces/" + spaceId + "/memories")
                        .header("Authorization", "Bearer " + eve.accessToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/spaces/" + spaceId + "/albums")
                        .header("Authorization", "Bearer " + eve.accessToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/spaces/" + spaceId + "/favorites")
                        .header("Authorization", "Bearer " + eve.accessToken()))
                .andExpect(status().isForbidden());

        // Bob accepts invitation and becomes MEMBER
        mockMvc.perform(post("/api/v1/invitations/" + inviteToken + "/accept")
                        .header("Authorization", "Bearer " + bob.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        // Reusing accepted token fails -> 400
        mockMvc.perform(post("/api/v1/invitations/" + inviteToken + "/accept")
                        .header("Authorization", "Bearer " + bob.accessToken()))
                .andExpect(status().isBadRequest());

        // Bob can view space & members
        mockMvc.perform(get("/api/v1/spaces/" + spaceId)
                        .header("Authorization", "Bearer " + bob.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Our Private Space"));

        // Bob (MEMBER) cannot update space or invite others
        mockMvc.perform(put("/api/v1/spaces/" + spaceId)
                        .header("Authorization", "Bearer " + bob.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Bob Rename"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/spaces/" + spaceId + "/invitations")
                        .header("Authorization", "Bearer " + bob.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", eveEmail))))
                .andExpect(status().isForbidden());

        // Alice removes Bob -> Bob loses access
        mockMvc.perform(delete("/api/v1/spaces/" + spaceId + "/members/" + bob.userId())
                        .header("Authorization", "Bearer " + alice.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/spaces/" + spaceId)
                        .header("Authorization", "Bearer " + bob.accessToken()))
                .andExpect(status().isForbidden());
    }

    private AuthUser register(String name, String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", name,
                                "email", email,
                                "password", "Password123!"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return new AuthUser(body.get("user").get("id").asText(), body.get("accessToken").asText());
    }

    private record AuthUser(String userId, String accessToken) {
    }
}
