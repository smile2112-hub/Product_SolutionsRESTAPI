package com.zest.zest.storage;

import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    StoredFile store(MultipartFile file) throws IOException;

    FileContent load(String key) throws IOException;

    void delete(String key) throws IOException;
}
