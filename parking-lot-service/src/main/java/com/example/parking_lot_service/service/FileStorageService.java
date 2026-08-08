package com.example.parking_lot_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@Slf4j
public class FileStorageService {

    private final Path fileStorageLocation;

    public FileStorageService(@Value("${storage.upload-dir:/app/parking-system/uploads/avatars}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            log.error("Không thể khởi tạo thư mục lưu trữ file!", ex);
            throw new RuntimeException("Lỗi hệ thống lưu trữ file. Vui lòng liên hệ quản trị viên!", ex);
        }
    }

    public String storeFile(MultipartFile file, String subFolder) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String contentType = file.getContentType();
        if (!contentType.startsWith("image/")) {
            throw new RuntimeException("Tập tin tải lên không phải là hình ảnh hợp lệ!");
        }

        String extension = getExtensionFromContentType(contentType);
        String uniqueFileName = UUID.randomUUID() + extension;

        try {
            Path targetDir = this.fileStorageLocation.getParent().resolve(subFolder);
            Files.createDirectories(targetDir);

            Path targetLocation = targetDir.resolve(uniqueFileName);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }

            log.info("Lưu file ảnh thành công [{}] tại: {}", contentType, targetLocation);
            return "/static/" + subFolder + "/" + uniqueFileName;

        } catch (IOException ex) {
            log.error("Lỗi ghi file vật lý: ", ex);
            throw new RuntimeException("Không thể lưu trữ tập tin hình ảnh. Vui lòng thử lại!", ex);
        }
    }

    private String getExtensionFromContentType(String contentType) {
        return switch (contentType) {
            case MediaType.IMAGE_PNG_VALUE -> ".png";
            case MediaType.IMAGE_GIF_VALUE -> ".gif";
            case "image/webp" -> ".webp";
            case "image/bmp" -> ".bmp";
            default -> ".jpg";
        };
    }
}