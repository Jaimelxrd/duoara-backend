package com.duoara.integration;

import com.duoara.media.storage.SignedDownloadUrl;
import com.duoara.media.storage.SignedUploadUrl;
import com.duoara.media.storage.StorageService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MediaMemoryAlbumSocialIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StorageService storageService;

    @Test
    void shouldHandleFullMediaMemoryAlbumCommentFavoriteWorkflow() throws Exception {
        String aliceEmail = "alice-" + UUID.randomUUID() + "@duoara.test";
        String bobEmail = "bob-" + UUID.randomUUID() + "@duoara.test";
        String eveEmail = "eve-" + UUID.randomUUID() + "@duoara.test";

        String aliceToken = register(aliceEmail, "Alice");
        String bobToken = register(bobEmail, "Bob");
        String eveToken = register(eveEmail, "Eve");

        String aliceSpaceId = createSpace(aliceToken, "Trip Space");
        String eveSpaceId = createSpace(eveToken, "Eve Private Space");

        // Invite Bob to Alice's space
        String inviteToken = invite(aliceToken, aliceSpaceId, bobEmail);
        mockMvc.perform(post("/api/v1/invitations/" + inviteToken + "/accept")
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isOk());

        // Mock Supabase Storage responses
        when(storageService.createSignedUploadUrl(anyString(), anyString()))
                .thenAnswer(inv -> new SignedUploadUrl(
                        "https://test.supabase.co/upload/" + inv.getArgument(0),
                        inv.getArgument(0),
                        Instant.now().plusSeconds(900)
                ));
        when(storageService.createSignedDownloadUrl(anyString(), anyInt()))
                .thenAnswer(inv -> new SignedDownloadUrl(
                        "https://test.supabase.co/download/" + inv.getArgument(0),
                        Instant.now().plusSeconds(900)
                ));

        // Bob requests upload URL
        MvcResult uploadUrlResult = mockMvc.perform(post("/api/v1/spaces/" + aliceSpaceId + "/media/upload-url")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "originalName", "beach.jpg",
                                "mimeType", "image/jpeg",
                                "fileSize", 204800,
                                "description", "Sunset photo"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uploadUrl").isNotEmpty())
                .andReturn();

        JsonNode uploadBody = objectMapper.readTree(uploadUrlResult.getResponse().getContentAsString());
        String mediaId = uploadBody.get("mediaId").asText();
        String storageKey = uploadBody.get("storageKey").asText();

        // Confirm fails if file is missing in storage
        when(storageService.objectExists(storageKey)).thenReturn(false);
        mockMvc.perform(post("/api/v1/spaces/" + aliceSpaceId + "/media/confirm")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("mediaId", mediaId))))
                .andExpect(status().isBadRequest());

        // Confirm succeeds once uploaded
        when(storageService.objectExists(storageKey)).thenReturn(true);
        mockMvc.perform(post("/api/v1/spaces/" + aliceSpaceId + "/media/confirm")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("mediaId", mediaId, "fileSize", 204800))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY"));

        // Eve cannot view media or download URL (RF15)
        mockMvc.perform(get("/api/v1/media/" + mediaId)
                        .header("Authorization", "Bearer " + eveToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/media/" + mediaId + "/download-url")
                        .header("Authorization", "Bearer " + eveToken))
                .andExpect(status().isForbidden());

        // Filter & search media
        mockMvc.perform(get("/api/v1/spaces/" + aliceSpaceId + "/media?type=image&search=sunset")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        // Download URL works for member
        mockMvc.perform(get("/api/v1/media/" + mediaId + "/download-url")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.downloadUrl").isNotEmpty());

        // Create memory & attach media
        MvcResult memoryResult = mockMvc.perform(post("/api/v1/spaces/" + aliceSpaceId + "/memories")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Beach Trip",
                                "description", "Unforgettable day",
                                "eventDate", "2027-01-15",
                                "locationName", "Inhambane"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String memoryId = objectMapper.readTree(memoryResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/memories/" + memoryId + "/media")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("mediaId", mediaId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.media.length()").value(1))
                .andExpect(jsonPath("$.contributors.length()").value(2));

        // Cross-space memory media association rejected (RF15)
        MvcResult eveMemoryResult = mockMvc.perform(post("/api/v1/spaces/" + eveSpaceId + "/memories")
                        .header("Authorization", "Bearer " + eveToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Eve Memory",
                                "eventDate", "2027-01-15"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String eveMemoryId = objectMapper.readTree(eveMemoryResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/memories/" + eveMemoryId + "/media")
                        .header("Authorization", "Bearer " + eveToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("mediaId", mediaId))))
                .andExpect(status().isForbidden());

        // Album creation & cross-space cover rejection
        mockMvc.perform(post("/api/v1/spaces/" + eveSpaceId + "/albums")
                        .header("Authorization", "Bearer " + eveToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Steal Cover",
                                "coverMediaId", mediaId
                        ))))
                .andExpect(status().isForbidden());

        MvcResult albumResult = mockMvc.perform(post("/api/v1/spaces/" + aliceSpaceId + "/albums")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "2027 Highlights",
                                "coverMediaId", mediaId
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String albumId = objectMapper.readTree(albumResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/albums/" + albumId + "/media")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("mediaId", mediaId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.media.length()").value(1));

        // Comments on media & memory
        MvcResult aliceCommentResult = mockMvc.perform(post("/api/v1/media/" + mediaId + "/comments")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("content", "Love this shot!"))))
                .andExpect(status().isCreated())
                .andReturn();
        String aliceCommentId = objectMapper.readTree(aliceCommentResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/memories/" + memoryId + "/comments")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("content", "Best trip ever"))))
                .andExpect(status().isCreated());

        // Bob (MEMBER) cannot delete Alice's comment
        mockMvc.perform(delete("/api/v1/comments/" + aliceCommentId)
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());

        // Alice can delete her own comment
        mockMvc.perform(delete("/api/v1/comments/" + aliceCommentId)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNoContent());

        // Favorites are individual per user
        mockMvc.perform(post("/api/v1/media/" + mediaId + "/favorite")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/spaces/" + aliceSpaceId + "/favorites")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/v1/spaces/" + aliceSpaceId + "/favorites")
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        mockMvc.perform(delete("/api/v1/media/" + mediaId + "/favorite")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNoContent());

        // Delete media removes from Supabase Storage
        mockMvc.perform(delete("/api/v1/media/" + mediaId)
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isNoContent());
        verify(storageService).deleteObject(storageKey);
    }

    private String register(String email, String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", name,
                                "email", email,
                                "password", "Password123!"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private String createSpace(String token, String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/spaces")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", name))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }

    private String invite(String ownerToken, String spaceId, String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/spaces/" + spaceId + "/invitations")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
