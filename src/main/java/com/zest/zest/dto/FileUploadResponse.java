package com.zest.zest.dto;

public class FileUploadResponse {

    private final String key;
    private final String downloadUrl;
    private final String contentType;
    private final long size;

    public FileUploadResponse(String key, String contentType, long size) {
        this.key = key;
        this.downloadUrl = "/api/v1/files/" + key;
        this.contentType = contentType;
        this.size = size;
    }

    public String getKey() {
        return key;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSize() {
        return size;
    }
}
