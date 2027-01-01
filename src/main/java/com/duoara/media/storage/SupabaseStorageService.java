package com.duoara.media.storage;

import com.duoara.exception.ExternalStorageException;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.util.Map;

@Service
@EnableConfigurationProperties(SupabaseStorageProperties.class)
public class SupabaseStorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(SupabaseStorageService.class);

    private final SupabaseStorageProperties properties;
    private final RestClient restClient;

    public SupabaseStorageService(SupabaseStorageProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder().build();
    }

    @Override
    public SignedUploadUrl createSignedUploadUrl(String storageKey, String contentType) {
        ensureConfigured();
        String baseUrl = normalizedBaseUrl();
        String endpoint = baseUrl + "/storage/v1/object/upload/sign/" + properties.getBucket() + "/" + storageKey;
        try {
            JsonNode response = restClient.post()
                    .uri(endpoint)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getServiceRoleKey())
                    .header("apikey", properties.getServiceRoleKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("upsert", false))
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null || !response.hasNonNull("url")) {
                throw new ExternalStorageException("Supabase Storage did not return a signed upload URL");
            }

            String relativeOrAbsolute = response.get("url").asText();
            String fullUrl = resolveStorageUrl(baseUrl, relativeOrAbsolute);
            Instant expiresAt = Instant.now().plusSeconds(properties.getSignedUrlExpiresSeconds());
            return new SignedUploadUrl(fullUrl, storageKey, expiresAt);
        } catch (RestClientException ex) {
            log.error("Failed to create signed upload URL for key={}", storageKey, ex);
            throw new ExternalStorageException("Failed to generate upload URL");
        }
    }

    @Override
    public SignedDownloadUrl createSignedDownloadUrl(String storageKey, int expiresInSeconds) {
        ensureConfigured();
        int ttl = expiresInSeconds > 0 ? expiresInSeconds : properties.getSignedUrlExpiresSeconds();
        String baseUrl = normalizedBaseUrl();
        String endpoint = baseUrl + "/storage/v1/object/sign/" + properties.getBucket() + "/" + storageKey;
        try {
            JsonNode response = restClient.post()
                    .uri(endpoint)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getServiceRoleKey())
                    .header("apikey", properties.getServiceRoleKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("expiresIn", ttl))
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null || !response.hasNonNull("signedURL")) {
                throw new ExternalStorageException("Supabase Storage did not return a signed download URL");
            }

            String fullUrl = resolveStorageUrl(baseUrl, response.get("signedURL").asText());
            return new SignedDownloadUrl(fullUrl, Instant.now().plusSeconds(ttl));
        } catch (RestClientException ex) {
            log.error("Failed to create signed download URL for key={}", storageKey, ex);
            throw new ExternalStorageException("Failed to generate download URL");
        }
    }

    @Override
    public boolean objectExists(String storageKey) {
        ensureConfigured();
        String endpoint = normalizedBaseUrl() + "/storage/v1/object/" + properties.getBucket() + "/" + storageKey;
        try {
            restClient.head()
                    .uri(endpoint)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getServiceRoleKey())
                    .header("apikey", properties.getServiceRoleKey())
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND || ex.getStatusCode() == HttpStatus.BAD_REQUEST) {
                return false;
            }
            log.error("Unexpected status checking object existence for key={}", storageKey, ex);
            throw new ExternalStorageException("Failed to verify uploaded file");
        } catch (RestClientException ex) {
            log.error("Failed to verify object existence for key={}", storageKey, ex);
            throw new ExternalStorageException("Failed to verify uploaded file");
        }
    }

    @Override
    public void deleteObject(String storageKey) {
        ensureConfigured();
        String endpoint = normalizedBaseUrl() + "/storage/v1/object/" + properties.getBucket() + "/" + storageKey;
        try {
            restClient.delete()
                    .uri(endpoint)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getServiceRoleKey())
                    .header("apikey", properties.getServiceRoleKey())
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                return;
            }
            log.error("Failed to delete object key={}", storageKey, ex);
            throw new ExternalStorageException("Failed to delete file from storage");
        } catch (RestClientException ex) {
            log.error("Failed to delete object key={}", storageKey, ex);
            throw new ExternalStorageException("Failed to delete file from storage");
        }
    }

    private void ensureConfigured() {
        if (properties.getUrl() == null || properties.getUrl().isBlank()
                || properties.getServiceRoleKey() == null || properties.getServiceRoleKey().isBlank()) {
            throw new ExternalStorageException("Supabase Storage is not configured");
        }
    }

    private String normalizedBaseUrl() {
        String url = properties.getUrl().trim();
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    private String resolveStorageUrl(String baseUrl, String pathOrUrl) {
        if (pathOrUrl.startsWith("http://") || pathOrUrl.startsWith("https://")) {
            return pathOrUrl;
        }
        String normalizedPath = pathOrUrl.startsWith("/") ? pathOrUrl : "/" + pathOrUrl;
        if (normalizedPath.startsWith("/storage/v1/")) {
            return baseUrl + normalizedPath;
        }
        return baseUrl + "/storage/v1" + normalizedPath;
    }
}
