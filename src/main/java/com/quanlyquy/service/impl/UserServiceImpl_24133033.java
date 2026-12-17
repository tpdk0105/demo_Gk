package com.quanlyquy.service.impl;

import com.quanlyquy.dto.ProfileForm_24133033;
import com.quanlyquy.entity.Role_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.exception.BusinessException_24133033;
import com.quanlyquy.exception.NotFoundException_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import com.quanlyquy.service.UserService_24133033;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl_24133033 implements UserService_24133033 {

    private final UserRepository_24133033 userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl_24133033(UserRepository_24133033 userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User_24133033 findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException_24133033("Không tìm thấy người dùng"));
    }

    @Override
    public List<User_24133033> findMembers() {
        return userRepository.findByRoleOrderByFullNameAsc(Role_24133033.USER);
    }

    @Override
    @Transactional
    public User_24133033 updateProfile(Long userId, ProfileForm_24133033 form) {
        User_24133033 user = findById(userId);
        String newPassword = form.getNewPassword();
        if (newPassword != null && !newPassword.isEmpty()) {
            if (form.getCurrentPassword() == null
                    || !passwordEncoder.matches(form.getCurrentPassword(), user.getPassword())) {
                throw new BusinessException_24133033("currentPassword", "Mật khẩu hiện tại không đúng");
            }
            if (!newPassword.equals(form.getConfirmPassword())) {
                throw new BusinessException_24133033("confirmPassword", "Mật khẩu nhập lại không khớp");
            }
            user.setPassword(passwordEncoder.encode(newPassword));
        }
        user.setFullName(form.getFullName().trim());
        user.setEmail(form.getEmail().trim());
        user.setPhone(form.getPhone() == null || form.getPhone().isBlank() ? null : form.getPhone().trim());
        return user;
    }
}
