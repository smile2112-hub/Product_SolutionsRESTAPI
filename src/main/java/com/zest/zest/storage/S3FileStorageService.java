package com.zest.zest.storage;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;

@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "s3")
public class S3FileStorageService implements FileStorageService {

    private static final Pattern FILE_KEY =
            Pattern.compile("[a-f0-9-]{36}(\\.[a-z0-9]{1,10})?");

    private final S3Client s3Client;
    private final String bucket;
    private final String prefix;

    public S3FileStorageService(
            S3Client s3Client,
            @Value("${app.storage.s3.bucket}") String bucket,
            @Value("${app.storage.s3.prefix:product-files}") String prefix) {
        if (bucket == null || bucket.isBlank()) {
            throw new IllegalStateException(
                    "AWS_S3_BUCKET must be set when STORAGE_PROVIDER=s3.");
        }
        this.s3Client = s3Client;
        this.bucket = bucket;
        this.prefix = prefix == null || prefix.isBlank() ? "product-files" : prefix;
    }

    @Override
    public StoredFile store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("A non-empty file is required.");
        }

        String key = UUID.randomUUID() + extension(file.getOriginalFilename());
        String contentType = contentType(file.getContentType());
        try (InputStream input = file.getInputStream()) {
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(objectKey(key))
                            .contentType(contentType)
                            .build(),
                    RequestBody.fromInputStream(input, file.getSize()));
        } catch (SdkException exception) {
            throw new IOException("Unable to upload file to S3.", exception);
        }
        return new StoredFile(key, contentType, file.getSize());
    }

    @Override
    public FileContent load(String key) throws IOException {
        try {
            ResponseInputStream<GetObjectResponse> object = s3Client.getObject(
                    GetObjectRequest.builder()
                            .bucket(bucket)
                            .key(objectKey(key))
                            .build());
            GetObjectResponse response = object.response();
            return new FileContent(
                    object,
                    contentType(response.contentType()),
                    response.contentLength());
        } catch (NoSuchKeyException exception) {
            throw new FileNotFoundException("File not found.");
        } catch (SdkException exception) {
            throw new IOException("Unable to download file from S3.", exception);
        }
    }

    @Override
    public void delete(String key) throws IOException {
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey(key))
                    .build());
        } catch (SdkException exception) {
            throw new IOException("Unable to delete file from S3.", exception);
        }
    }

    private String objectKey(String key) throws IOException {
        if (key == null || !FILE_KEY.matcher(key).matches()) {
            throw new IOException("Invalid file key.");
        }
        return prefix + "/" + key;
    }

    private String extension(String originalFilename) {
        if (originalFilename == null) {
            return "";
        }
        String filename = originalFilename.replace('\\', '/');
        int separator = filename.lastIndexOf('/');
        int dot = filename.lastIndexOf('.');
        if (dot <= separator || dot == filename.length() - 1) {
            return "";
        }
        String extension = filename.substring(dot + 1).toLowerCase(Locale.ROOT);
        return extension.matches("[a-z0-9]{1,10}") ? "." + extension : "";
    }

    private String contentType(String contentType) {
        return contentType == null || contentType.isBlank()
                ? "application/octet-stream"
                : contentType;
    }
}
