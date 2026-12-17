package com.quanlyquy.service;

import com.quanlyquy.dto.ProfileForm_24133033;
import com.quanlyquy.entity.User_24133033;

import java.util.List;

public interface UserService_24133033 {

    User_24133033 findById(Long id);

    /** Thành viên có vai trò USER, sắp theo họ tên. */
    List<User_24133033> findMembers();

    /** Cập nhật thông tin cá nhân, đổi mật khẩu nếu có nhập mật khẩu mới. */
    User_24133033 updateProfile(Long userId, ProfileForm_24133033 form);
}
