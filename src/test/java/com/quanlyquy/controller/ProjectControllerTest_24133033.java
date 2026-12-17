package com.quanlyquy.controller;

import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.Project_24133033;
import com.quanlyquy.repository.CategoryRepository_24133033;
import com.quanlyquy.repository.ProjectRepository_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Câu 4: khai báo và xem chi tiết nhiệm vụ có ảnh minh chứng lưu trong thư mục trên web. */
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class ProjectControllerTest_24133033 {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository_24133033 userRepository;

    @Autowired
    private CategoryRepository_24133033 categoryRepository;

    @Autowired
    private ProjectRepository_24133033 projectRepository;

    private Long monthlyCategoryId() {
        return categoryRepository.findAll().stream().filter(c -> c.getCode().equals("DQ")).findFirst().orElseThrow().getId();
    }

    private Project_24133033 declare(MockHttpSession session) throws Exception {
        MockMultipartFile image = new MockMultipartFile("evidence", "bien-lai.png", "image/png", PNG);
        MvcResult result = mockMvc.perform(multipart("/user/projects/save").file(image).session(session)
                        .param("name", "Đóng phí tháng 1 năm 2026")
                        .param("description", "Chuyển khoản qua ngân hàng")
                        .param("amount", "50000")
                        .param("taskDate", "2026-01-15")
                        .param("categoryId", monthlyCategoryId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("successMessage"))
                .andReturn();
        String url = result.getResponse().getRedirectedUrl();
        Long id = Long.valueOf(url.substring(url.lastIndexOf('/') + 1));
        return projectRepository.findById(id).orElseThrow();
    }

    @Test
    void khaiBaoNhiemVuLuuAnhVaoThuMucTrenWeb() throws Exception {
        Project_24133033 project = declare(TestSupport_24133033.loginAs(userRepository, "user02"));

        assertThat(project.getStatus()).isEqualTo(ApprovalStatus_24133033.PENDING);
        assertThat(project.getCode()).matches("NV\\d{5}");
        assertThat(project.getUser().getUsername()).isEqualTo("user02");
        assertThat(project.getEvidenceImage()).startsWith("/uploads/evidence/").endsWith(".png");
        Path saved = Paths.get("target/test-uploads").resolve(project.getEvidenceImage().substring("/uploads/".length()));
        assertThat(Files.exists(saved)).isTrue();
    }

    @Test
    void khaiBaoThieuAnhHoacThieuThongTinThiBaoLoi() throws Exception {
        long before = projectRepository.count();
        mockMvc.perform(multipart("/user/projects/save")
                        .session(TestSupport_24133033.loginAs(userRepository, "user02"))
                        .param("name", "").param("amount", "50000").param("taskDate", "2026-01-15")
                        .param("categoryId", monthlyCategoryId().toString()))
                .andExpect(view().name("user/project-form"))
                .andExpect(model().attributeHasFieldErrors("projectForm", "name"));
        mockMvc.perform(multipart("/user/projects/save")
                        .session(TestSupport_24133033.loginAs(userRepository, "user02"))
                        .param("name", "Có tên").param("amount", "50000").param("taskDate", "2026-01-15")
                        .param("categoryId", monthlyCategoryId().toString()))
                .andExpect(view().name("user/project-form"))
                .andExpect(model().hasErrors());
        MockMultipartFile notImage = new MockMultipartFile("evidence", "virus.exe", "application/octet-stream", PNG);
        mockMvc.perform(multipart("/user/projects/save").file(notImage)
                        .session(TestSupport_24133033.loginAs(userRepository, "user02"))
                        .param("name", "Có tên").param("amount", "50000").param("taskDate", "2026-01-15")
                        .param("categoryId", monthlyCategoryId().toString()))
                .andExpect(view().name("user/project-form"))
                .andExpect(model().hasErrors());
        assertThat(projectRepository.count()).isEqualTo(before);
    }

    @Test
    void xemChiTietNhiemVuCuaMinh() throws Exception {
        MockHttpSession session = TestSupport_24133033.loginAs(userRepository, "user02");
        Project_24133033 project = declare(session);
        mockMvc.perform(get("/user/projects/" + project.getId()).session(session))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/WEB-INF/views/project-detail.jsp"))
                .andExpect(model().attributeExists("project"));
    }

    @Test
    void khongXemDuocNhiemVuCuaNguoiKhac() throws Exception {
        Project_24133033 project = declare(TestSupport_24133033.loginAs(userRepository, "user02"));
        mockMvc.perform(get("/user/projects/" + project.getId())
                        .session(TestSupport_24133033.loginAs(userRepository, "user03")))
                .andExpect(status().isNotFound());
    }

    @Test
    void danhSachNhiemVuCuaToiPhanTrang10() throws Exception {
        MvcResult result = mockMvc.perform(get("/user/projects").session(TestSupport_24133033.loginAs(userRepository, "user01")))
                .andExpect(status().isOk())
                .andReturn();
        org.springframework.data.domain.Page<?> page =
                (org.springframework.data.domain.Page<?>) result.getModelAndView().getModel().get("pageData");
        assertThat(page.getSize()).isEqualTo(10);
        assertThat(page.getContent()).hasSizeLessThanOrEqualTo(10);
        assertThat(page.getTotalElements()).isGreaterThan(10);
    }

    @Test
    void khongSuaXoaDuocNhiemVuDaDuyet() throws Exception {
        MockHttpSession session = TestSupport_24133033.loginAs(userRepository, "user02");
        Project_24133033 project = declare(session);
        project.setStatus(ApprovalStatus_24133033.APPROVED);
        projectRepository.flush();

        mockMvc.perform(get("/user/projects/" + project.getId() + "/edit").session(session))
                .andExpect(redirectedUrl("/user/projects/" + project.getId()));
        mockMvc.perform(post("/user/projects/" + project.getId() + "/delete").session(session))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(projectRepository.existsById(project.getId())).isTrue();
    }

    @Test
    void deXuatDanhMucChoDuyet() throws Exception {
        mockMvc.perform(post("/user/categories/propose")
                        .session(TestSupport_24133033.loginAs(userRepository, "user04"))
                        .param("code", "DL").param("name", "Quỹ du lịch").param("type", "THU"))
                .andExpect(redirectedUrl("/user/categories/propose"));
        assertThat(categoryRepository.findAll()).anyMatch(c -> c.getCode().equals("DL")
                && c.getStatus() == ApprovalStatus_24133033.PENDING);
    }
}
