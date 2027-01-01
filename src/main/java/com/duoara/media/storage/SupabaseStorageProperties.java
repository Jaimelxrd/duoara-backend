package com.duoara.media.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.storage.supabase")
public class SupabaseStorageProperties {

    private String url = "";
    private String serviceRoleKey = "";
    private String bucket = "duoara-media";
    private int signedUrlExpiresSeconds = 900;

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getServiceRoleKey() { return serviceRoleKey; }
    public void setServiceRoleKey(String serviceRoleKey) { this.serviceRoleKey = serviceRoleKey; }
    public String getBucket() { return bucket; }
    public void setBucket(String bucket) { this.bucket = bucket; }
    public int getSignedUrlExpiresSeconds() { return signedUrlExpiresSeconds; }
    public void setSignedUrlExpiresSeconds(int signedUrlExpiresSeconds) { this.signedUrlExpiresSeconds = signedUrlExpiresSeconds; }
}
