package com.quanlyquy.controller;

import com.quanlyquy.common.AppConstants_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import org.springframework.mock.web.MockHttpSession;

/** Hàm dùng chung cho các lớp test. */
final class TestSupport_24133033 {

    private TestSupport_24133033() {
    }

    /** Tạo session như sau khi đăng nhập thành công. */
    static MockHttpSession loginAs(UserRepository_24133033 userRepository, String username) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AppConstants_24133033.SESSION_USER, userRepository.findByUsername(username).orElseThrow());
        return session;
    }
}
