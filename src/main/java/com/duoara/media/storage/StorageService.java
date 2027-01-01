package com.duoara.media.storage;

public interface StorageService {

    SignedUploadUrl createSignedUploadUrl(String storageKey, String contentType);

    SignedDownloadUrl createSignedDownloadUrl(String storageKey, int expiresInSeconds);

    boolean objectExists(String storageKey);

    void deleteObject(String storageKey);
}
