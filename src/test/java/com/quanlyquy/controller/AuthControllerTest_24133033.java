package com.quanlyquy.controller;

import com.quanlyquy.common.AppConstants_24133033;
import com.quanlyquy.entity.Role_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Câu 2: Đăng ký, Đăng nhập, Đăng xuất bằng Session và phân quyền theo vai trò. */
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class AuthControllerTest_24133033 {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository_24133033 userRepository;

    @Test
    void dangKyThanhCongThiVeTrangDangNhapVaMatKhauDuocMaHoa() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "sv_moi").param("fullName", "Sinh Viên Mới")
                        .param("email", "svmoi@example.com").param("phone", "0987654321")
                        .param("password", "matkhau1").param("confirmPassword", "matkhau1"))
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("successMessage"));

        User_24133033 user = userRepository.findByUsername("sv_moi").orElseThrow();
        assertThat(user.getRole()).isEqualTo(Role_24133033.USER);
        assertThat(user.getPassword()).startsWith("$2").isNotEqualTo("matkhau1");
    }

    @Test
    void dangKyTrungTenDangNhapThiBaoLoi() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "user01").param("fullName", "Ai Đó")
                        .param("email", "aido@example.com").param("phone", "")
                        .param("password", "123456").param("confirmPassword", "123456"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "username"));
    }

    @Test
    void dangKyMatKhauKhongKhopVaThieuThongTinThiBaoLoi() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "abc_def").param("fullName", "")
                        .param("email", "sai-email").param("password", "123456").param("confirmPassword", "654321"))
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "fullName", "email"));

        mockMvc.perform(post("/register")
                        .param("username", "abc_def").param("fullName", "Abc")
                        .param("email", "abc@example.com").param("password", "123456").param("confirmPassword", "654321"))
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "confirmPassword"));
        assertThat(userRepository.existsByUsername("abc_def")).isFalse();
    }

    @Test
    void dangNhapThanhCongThiVaoTrangChuCuaUserVaLuuSession() throws Exception {
        MvcResult result = mockMvc.perform(post("/login").param("username", "user01").param("password", "123456"))
                .andExpect(redirectedUrl("/user/dashboard"))
                .andReturn();
        Object sessionUser = result.getRequest().getSession().getAttribute(AppConstants_24133033.SESSION_USER);
        assertThat(sessionUser).isInstanceOf(User_24133033.class);
        assertThat(((User_24133033) sessionUser).getUsername()).isEqualTo("user01");
    }

    @Test
    void adminDangNhapThiVaoTrangAdmin() throws Exception {
        mockMvc.perform(post("/login").param("username", "admin").param("password", "123456"))
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    void dangNhapSaiThiQuayLaiTrangDangNhap() throws Exception {
        MvcResult result = mockMvc.perform(post("/login").param("username", "user01").param("password", "sai"))
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("errorMessage"))
                .andReturn();
        assertThat(result.getRequest().getSession().getAttribute(AppConstants_24133033.SESSION_USER)).isNull();
    }

    @Test
    void dangXuatThiXoaSession() throws Exception {
        MockHttpSession session = TestSupport_24133033.loginAs(userRepository, "user01");
        mockMvc.perform(get("/logout").session(session)).andExpect(redirectedUrl("/login"));
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void chuaDangNhapThiKhongVaoDuocTrangCanDangNhap() throws Exception {
        mockMvc.perform(get("/user/dashboard")).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/user/projects")).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/admin/projects")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void phanQuyenTheoVaiTro() throws Exception {
        mockMvc.perform(get("/admin/projects").session(TestSupport_24133033.loginAs(userRepository, "user01")))
                .andExpect(redirectedUrl("/user/dashboard"));
        mockMvc.perform(get("/user/dashboard").session(TestSupport_24133033.loginAs(userRepository, "admin")))
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    void trangChuVaTrangDangNhapHienThiDuoc() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("/WEB-INF/views/home.jsp"));
        mockMvc.perform(get("/login")).andExpect(forwardedUrl("/WEB-INF/views/auth/login.jsp"));
        mockMvc.perform(get("/login").session(TestSupport_24133033.loginAs(userRepository, "user01")))
                .andExpect(redirectedUrl("/user/dashboard"));
    }
}
