package com.quanlyquy.service.impl;

import com.quanlyquy.exception.BusinessException_24133033;

/** Hàm tiện ích dùng chung cho tầng Service. */
final class SearchUtils_24133033 {

    private SearchUtils_24133033() {
    }

    /** Chuyển từ khóa thành mẫu LIKE "%từ khóa%" viết thường; null nếu để trống. */
    static String toLikePattern(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        String escaped = keyword.trim().toLowerCase().replace("%", "").replace("_", "");
        return escaped.isEmpty() ? null : "%" + escaped + "%";
    }

    /** Lý do từ chối là bắt buộc, tối đa 500 ký tự. */
    static String requireReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessException_24133033("rejectReason", "Vui lòng nhập lý do từ chối");
        }
        String trimmed = reason.trim();
        if (trimmed.length() > 500) {
            throw new BusinessException_24133033("rejectReason", "Lý do từ chối tối đa 500 ký tự");
        }
        return trimmed;
    }
}
