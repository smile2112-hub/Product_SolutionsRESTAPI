package com.zest.zest.controller;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.util.regex.Pattern;

import com.zest.zest.dto.FileUploadResponse;
import com.zest.zest.storage.FileContent;
import com.zest.zest.storage.FileStorageService;
import com.zest.zest.storage.StoredFile;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    private static final Pattern FILE_KEY =
            Pattern.compile("[a-f0-9-]{36}(\\.[a-z0-9]{1,10})?");

    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping
    public ResponseEntity<FileUploadResponse> upload(
            @RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A non-empty file is required.");
        }

        StoredFile storedFile = fileStorageService.store(file);
        FileUploadResponse response = new FileUploadResponse(
                storedFile.key(), storedFile.contentType(), storedFile.size());
        return ResponseEntity.created(URI.create(response.getDownloadUrl()))
                .body(response);
    }

    @GetMapping("/{key:.+}")
    public ResponseEntity<InputStreamResource> download(
            @PathVariable String key) throws IOException {
        validateKey(key);
        FileContent file;
        try {
            file = fileStorageService.load(key);
        } catch (FileNotFoundException exception) {
            return ResponseEntity.notFound().build();
        }

        MediaType contentType;
        try {
            contentType = MediaType.parseMediaType(file.contentType());
        } catch (InvalidMediaTypeException exception) {
            contentType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(contentType)
                .contentLength(file.size())
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(key).build().toString())
                .body(new InputStreamResource(file.inputStream()));
    }

    @DeleteMapping("/{key:.+}")
    public ResponseEntity<Void> delete(@PathVariable String key) throws IOException {
        validateKey(key);
        fileStorageService.delete(key);
        return ResponseEntity.noContent().build();
    }

    private void validateKey(String key) {
        if (key == null || !FILE_KEY.matcher(key).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file key.");
        }
    }
}
