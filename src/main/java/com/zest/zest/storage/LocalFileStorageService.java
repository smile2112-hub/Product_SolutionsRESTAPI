package com.zest.zest.storage;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageService implements FileStorageService {

    private static final Pattern FILE_KEY =
            Pattern.compile("[a-f0-9-]{36}(\\.[a-z0-9]{1,10})?");

    private final Path root;

    public LocalFileStorageService(
            @Value("${app.storage.local-directory:uploads}") String directory) {
        this.root = Path.of(directory).toAbsolutePath().normalize();
    }

    @Override
    public StoredFile store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("A non-empty file is required.");
        }

        String key = UUID.randomUUID() + extension(file.getOriginalFilename());
        Files.createDirectories(root);
        try (InputStream input = file.getInputStream()) {
            Files.copy(input, resolve(key), StandardCopyOption.REPLACE_EXISTING);
        }
        return new StoredFile(key, contentType(file.getContentType()), file.getSize());
    }

    @Override
    public FileContent load(String key) throws IOException {
        Path path = resolve(key);
        if (!Files.isRegularFile(path)) {
            throw new FileNotFoundException("File not found.");
        }
        String contentType = Files.probeContentType(path);
        return new FileContent(
                Files.newInputStream(path),
                contentType == null ? "application/octet-stream" : contentType,
                Files.size(path));
    }

    @Override
    public void delete(String key) throws IOException {
        Files.deleteIfExists(resolve(key));
    }

    private Path resolve(String key) throws IOException {
        if (key == null || !FILE_KEY.matcher(key).matches()) {
            throw new IOException("Invalid file key.");
        }
        Path path = root.resolve(key).normalize();
        if (!path.startsWith(root)) {
            throw new IOException("Invalid file key.");
        }
        return path;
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
