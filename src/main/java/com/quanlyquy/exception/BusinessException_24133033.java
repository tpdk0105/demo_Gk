package com.quanlyquy.exception;

/** Lỗi nghiệp vụ, thông báo được hiển thị lại cho người dùng. */
public class BusinessException_24133033 extends RuntimeException {

    /** Tên trường của form bị lỗi (có thể null nếu là lỗi chung). */
    private final String field;

    public BusinessException_24133033(String message) {
        this(null, message);
    }

    public BusinessException_24133033(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
