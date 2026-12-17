package com.quanlyquy.service.impl;

import com.quanlyquy.exception.BusinessException_24133033;
import com.quanlyquy.service.FileStorageService_24133033;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Lưu ảnh minh chứng vào thư mục {@code app.upload-dir}, phục vụ trên web tại /uploads/**. */
@Service
public class FileStorageServiceImpl_24133033 implements FileStorageService_24133033 {

    public static final String WEB_PREFIX = "/uploads/";
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final Path rootDir;

    public FileStorageServiceImpl_24133033(@Value("${app.upload-dir}") String uploadDir) {
        this.rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public String storeImage(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException_24133033("evidence", "Vui lòng chọn ảnh minh chứng");
        }
        String extension = extensionOf(file.getOriginalFilename());
        String contentType = file.getContentType();
        if (!ALLOWED_EXTENSIONS.contains(extension) || contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException_24133033("evidence", "Chỉ nhận ảnh JPG, PNG, GIF hoặc WEBP");
        }
        String fileName = UUID.randomUUID() + "." + extension;
        Path target = resolve(folder + "/" + fileName);
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(target.getParent());
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Không lưu được ảnh minh chứng", e);
        }
        return WEB_PREFIX + folder + "/" + fileName;
    }

    @Override
    public void delete(String webPath) {
        if (webPath == null || !webPath.startsWith(WEB_PREFIX)) {
            return;
        }
        try {
            Files.deleteIfExists(resolve(webPath.substring(WEB_PREFIX.length())));
        } catch (IOException | BusinessException_24133033 e) {
            // Không xóa được ảnh cũ thì bỏ qua, không ảnh hưởng dữ liệu
        }
    }

    /** Đường dẫn tuyệt đối trong thư mục upload; chặn đường dẫn trỏ ra ngoài thư mục. */
    private Path resolve(String relative) {
        Path path = rootDir.resolve(relative).normalize();
        if (!path.startsWith(rootDir)) {
            throw new BusinessException_24133033("evidence", "Đường dẫn file không hợp lệ");
        }
        return path;
    }

    private static String extensionOf(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
