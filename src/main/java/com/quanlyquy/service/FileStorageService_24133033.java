package com.quanlyquy.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService_24133033 {

    /**
     * Lưu ảnh vào thư mục upload trên web và trả về đường dẫn web, ví dụ /uploads/evidence/abc.png.
     * Chỉ nhận ảnh JPG, PNG, GIF, WEBP.
     */
    String storeImage(MultipartFile file, String folder);

    /** Xóa file theo đường dẫn web (bỏ qua nếu không tồn tại). */
    void delete(String webPath);
}
