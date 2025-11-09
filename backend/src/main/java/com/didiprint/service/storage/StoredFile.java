package com.didiprint.service.storage;

import java.nio.file.Path;

public record StoredFile(
        String originalFilename,
        String storedFilename,
        String contentType,
        long size,
        Path absolutePath
) {
}

