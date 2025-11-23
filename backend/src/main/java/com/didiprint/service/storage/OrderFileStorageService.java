package com.didiprint.service.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class OrderFileStorageService {

    private final Path rootDirectory;

    public OrderFileStorageService(@Value("${app.storage.order-dir:uploads/orders}") String orderDir) {
        this.rootDirectory = Paths.get(orderDir).toAbsolutePath().normalize();
        initDirectory();
    }

    public StoredFile store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        String filename = file.getOriginalFilename();
        String originalName = StringUtils.cleanPath(filename != null ? filename : "unknown");
        String extension = "";
        int extIndex = originalName.lastIndexOf('.');
        if (extIndex > -1 && extIndex < originalName.length() - 1) {
            extension = originalName.substring(extIndex);
        }

        String timestamp = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now());
        String storedName = timestamp + "-" + UUID.randomUUID() + extension;
        Path target = rootDirectory.resolve(storedName);

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("保存文件失败", e);
        }

        return new StoredFile(
                originalName,
                storedName,
                file.getContentType(),
                file.getSize(),
                target
        );
    }

    public Resource loadAsResource(String storedFilename) {
        if (storedFilename == null || storedFilename.isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        try {
            Path file = rootDirectory.resolve(storedFilename).normalize();
            Resource resource = new UrlResource(Objects.requireNonNull(file.toUri()));
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
        } catch (IOException ex) {
            throw new RuntimeException("无法读取文件", ex);
        }
        throw new RuntimeException("文件不存在或不可读");
    }

    private void initDirectory() {
        try {
            Files.createDirectories(rootDirectory);
        } catch (IOException e) {
            throw new RuntimeException("无法创建文件存储目录", e);
        }
    }
}
