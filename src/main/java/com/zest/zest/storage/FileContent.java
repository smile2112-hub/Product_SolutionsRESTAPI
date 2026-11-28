package com.zest.zest.storage;

import java.io.InputStream;

public record FileContent(InputStream inputStream, String contentType, long size) {
}
