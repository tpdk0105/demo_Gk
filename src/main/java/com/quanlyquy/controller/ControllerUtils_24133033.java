package com.quanlyquy.controller;

import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.exception.BusinessException_24133033;
import org.springframework.validation.BindingResult;

/** Hàm tiện ích dùng chung cho các Controller. */
final class ControllerUtils_24133033 {

    private ControllerUtils_24133033() {
    }

    /** Đổi tham số trạng thái trên URL thành enum; giá trị rỗng hoặc sai thì bỏ lọc. */
    static ApprovalStatus_24133033 parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return ApprovalStatus_24133033.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Gắn lỗi nghiệp vụ vào form: lỗi theo trường nếu có, ngược lại là lỗi chung. */
    static void reject(BindingResult result, BusinessException_24133033 e) {
        if (e.getField() != null && result.getTarget() != null
                && hasProperty(result.getTarget(), e.getField())) {
            result.rejectValue(e.getField(), "business", e.getMessage());
        } else {
            result.reject("business", e.getMessage());
        }
    }

    private static boolean hasProperty(Object target, String field) {
        try {
            target.getClass().getDeclaredField(field);
            return true;
        } catch (NoSuchFieldException ex) {
            return false;
        }
    }
}
