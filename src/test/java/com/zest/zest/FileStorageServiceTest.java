package com.zest.zest;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

import com.zest.zest.storage.FileContent;
import com.zest.zest.storage.LocalFileStorageService;
import com.zest.zest.storage.S3FileStorageService;
import com.zest.zest.storage.StoredFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

class FileStorageServiceTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void localStorageSavesAndReadsFilesOutsideTheOriginalFilenamePath() throws IOException {
        LocalFileStorageService storage =
                new LocalFileStorageService(temporaryDirectory.toString());
        MockMultipartFile file = new MockMultipartFile(
                "file", "../../private.txt", "text/plain", "cloud-ready".getBytes());

        StoredFile stored = storage.store(file);
        FileContent content = storage.load(stored.key());
        try (var input = content.inputStream()) {
            assertArrayEquals("cloud-ready".getBytes(), input.readAllBytes());
        }
        assertThrows(IOException.class, () -> storage.load("../private.txt"));
        storage.delete(stored.key());
        assertThrows(IOException.class, () -> storage.load(stored.key()));
    }

    @Test
    void s3StorageWritesUnderTheConfiguredPrivatePrefix() throws IOException {
        AtomicReference<PutObjectRequest> capturedRequest = new AtomicReference<>();
        S3Client s3Client = (S3Client) Proxy.newProxyInstance(
                S3Client.class.getClassLoader(),
                new Class<?>[] {S3Client.class},
                (proxy, method, arguments) -> {
                    if (method.getName().equals("putObject")
                            && arguments[0] instanceof PutObjectRequest request) {
                        capturedRequest.set(request);
                        return PutObjectResponse.builder().build();
                    }
                    if (method.getName().equals("close")) {
                        return null;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        S3FileStorageService storage =
                new S3FileStorageService(s3Client, "product-bucket", "product-files");
        MockMultipartFile file = new MockMultipartFile(
                "file", "manual.pdf", "application/pdf", "contents".getBytes());

        StoredFile stored = storage.store(file);

        assertNotNull(stored.key());
        PutObjectRequest request = capturedRequest.get();
        assertEquals("product-bucket", request.bucket());
        assertEquals("product-files/" + stored.key(), request.key());
        assertEquals("application/pdf", request.contentType());
    }
}
