package com.quanlyquy.service.impl;

import com.quanlyquy.dto.RegisterForm_24133033;
import com.quanlyquy.entity.Role_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.exception.BusinessException_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import com.quanlyquy.service.AuthService_24133033;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthServiceImpl_24133033 implements AuthService_24133033 {

    private final UserRepository_24133033 userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl_24133033(UserRepository_24133033 userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User_24133033 register(RegisterForm_24133033 form) {
        String username = form.getUsername().trim();
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException_24133033("username", "Tên đăng nhập đã tồn tại");
        }
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException_24133033("confirmPassword", "Mật khẩu nhập lại không khớp");
        }
        User_24133033 user = new User_24133033(username, passwordEncoder.encode(form.getPassword()),
                form.getFullName().trim(), form.getEmail().trim(), blankToNull(form.getPhone()), Role_24133033.USER);
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User_24133033> login(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }
        return userRepository.findByUsername(username.trim())
                .filter(u -> passwordEncoder.matches(password, u.getPassword()));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
