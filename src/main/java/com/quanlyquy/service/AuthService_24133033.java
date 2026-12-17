package com.quanlyquy.service;

import com.quanlyquy.dto.RegisterForm_24133033;
import com.quanlyquy.entity.User_24133033;

import java.util.Optional;

public interface AuthService_24133033 {

    /** Đăng ký tài khoản mới với vai trò USER. Ném BusinessException nếu trùng tên đăng nhập hoặc mật khẩu không khớp. */
    User_24133033 register(RegisterForm_24133033 form);

    /** Trả về người dùng nếu đúng tên đăng nhập và mật khẩu. */
    Optional<User_24133033> login(String username, String password);
}
