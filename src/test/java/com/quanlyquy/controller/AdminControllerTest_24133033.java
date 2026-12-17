package com.quanlyquy.controller;

import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.Category_24133033;
import com.quanlyquy.entity.Project_24133033;
import com.quanlyquy.repository.CategoryRepository_24133033;
import com.quanlyquy.repository.ProjectRepository_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Câu 5: Admin duyệt / từ chối có lý do, CRUD Project và Category, tìm theo tên hoặc mã, phân trang 10. */
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class AdminControllerTest_24133033 {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository_24133033 userRepository;

    @Autowired
    private ProjectRepository_24133033 projectRepository;

    @Autowired
    private CategoryRepository_24133033 categoryRepository;

    private MockHttpSession admin() {
        return TestSupport_24133033.loginAs(userRepository, "admin");
    }

    @SuppressWarnings("unchecked")
    private <T> Page<T> page(MvcResult result) {
        return (Page<T>) result.getModelAndView().getModel().get("pageData");
    }

    private Project_24133033 firstPending() {
        return projectRepository.findAll().stream()
                .filter(p -> p.getStatus() == ApprovalStatus_24133033.PENDING).findFirst().orElseThrow();
    }

    @Test
    void danhSachNhiemVuPhanTrang10() throws Exception {
        MvcResult page1 = mockMvc.perform(get("/admin/projects").session(admin()))
                .andExpect(status().isOk()).andReturn();
        Page<Project_24133033> p1 = page(page1);
        assertThat(p1.getSize()).isEqualTo(10);
        assertThat(p1.getContent()).hasSize(10);
        assertThat(p1.getTotalElements()).isEqualTo(projectRepository.count());

        MvcResult page2 = mockMvc.perform(get("/admin/projects").param("page", "2").session(admin())).andReturn();
        Page<Project_24133033> p2 = page(page2);
        assertThat(p2.getNumber()).isEqualTo(1);
        assertThat(p2.getContent()).doesNotContainAnyElementsOf(p1.getContent());
    }

    @Test
    void timNhiemVuTheoTenHoacMa() throws Exception {
        Page<Project_24133033> byName = page(mockMvc.perform(get("/admin/projects")
                .param("keyword", "THÁNG 3").session(admin())).andReturn());
        assertThat(byName.getContent()).isNotEmpty()
                .allMatch(p -> p.getName().toLowerCase().contains("tháng 3"));

        Project_24133033 any = projectRepository.findAll().get(0);
        Page<Project_24133033> byCode = page(mockMvc.perform(get("/admin/projects")
                .param("keyword", any.getCode().toLowerCase()).session(admin())).andReturn());
        assertThat(byCode.getContent()).extracting(Project_24133033::getCode).containsExactly(any.getCode());

        Page<Project_24133033> pending = page(mockMvc.perform(get("/admin/projects")
                .param("status", "PENDING").session(admin())).andReturn());
        assertThat(pending.getContent()).allMatch(p -> p.getStatus() == ApprovalStatus_24133033.PENDING);
    }

    @Test
    void duyetNhiemVu() throws Exception {
        Project_24133033 project = firstPending();
        mockMvc.perform(post("/admin/projects/" + project.getId() + "/approve").session(admin()))
                .andExpect(redirectedUrl("/admin/projects/" + project.getId()));
        Project_24133033 reloaded = projectRepository.findDetailById(project.getId()).orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(ApprovalStatus_24133033.APPROVED);
        assertThat(reloaded.getReviewedBy().getUsername()).isEqualTo("admin");
        assertThat(reloaded.getReviewedAt()).isNotNull();
    }

    @Test
    void tuChoiPhaiCoLyDo() throws Exception {
        Project_24133033 project = firstPending();
        mockMvc.perform(post("/admin/projects/" + project.getId() + "/reject").param("rejectReason", "  ")
                        .session(admin()))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(projectRepository.findById(project.getId()).orElseThrow().getStatus())
                .isEqualTo(ApprovalStatus_24133033.PENDING);

        mockMvc.perform(post("/admin/projects/" + project.getId() + "/reject")
                        .param("rejectReason", "Biên lai không đúng số tiền")
                        .param("back", "/admin/projects?status=PENDING&page=1")
                        .session(admin()))
                .andExpect(redirectedUrl("/admin/projects?status=PENDING&page=1"));
        Project_24133033 reloaded = projectRepository.findById(project.getId()).orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(ApprovalStatus_24133033.REJECTED);
        assertThat(reloaded.getRejectReason()).isEqualTo("Biên lai không đúng số tiền");
    }

    @Test
    void adminSuaVaXoaNhiemVu() throws Exception {
        Project_24133033 project = firstPending();
        mockMvc.perform(get("/admin/projects/" + project.getId() + "/edit").session(admin()))
                .andExpect(view().name("admin/project-form"))
                .andExpect(model().attributeExists("projectForm", "members", "categories"));
        mockMvc.perform(post("/admin/projects/save").session(admin())
                        .param("id", project.getId().toString())
                        .param("userId", project.getUser().getId().toString())
                        .param("name", "Tên đã sửa")
                        .param("amount", "60000")
                        .param("taskDate", project.getTaskDate().toString())
                        .param("categoryId", project.getCategory().getId().toString()))
                .andExpect(redirectedUrl("/admin/projects/" + project.getId()));
        Project_24133033 updated = projectRepository.findById(project.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Tên đã sửa");
        assertThat(updated.getAmount()).isEqualTo(60_000L);

        mockMvc.perform(post("/admin/projects/" + project.getId() + "/delete").session(admin()))
                .andExpect(redirectedUrl("/admin/projects"));
        assertThat(projectRepository.existsById(project.getId())).isFalse();
    }

    @Test
    void crudDanhMucVaTimKiem() throws Exception {
        // Thêm
        mockMvc.perform(post("/admin/categories/save").session(admin())
                        .param("code", "qt").param("name", "Quà tặng").param("type", "CHI"))
                .andExpect(redirectedUrl("/admin/categories"));
        Category_24133033 created = categoryRepository.findAll().stream()
                .filter(c -> c.getCode().equals("QT")).findFirst().orElseThrow();
        assertThat(created.getStatus()).isEqualTo(ApprovalStatus_24133033.APPROVED);

        // Trùng mã
        mockMvc.perform(post("/admin/categories/save").session(admin())
                        .param("code", "QT").param("name", "Trùng").param("type", "THU"))
                .andExpect(view().name("admin/category-form"))
                .andExpect(model().attributeHasFieldErrors("categoryForm", "code"));

        // Sửa
        mockMvc.perform(post("/admin/categories/save").session(admin())
                        .param("id", created.getId().toString())
                        .param("code", "QT").param("name", "Quà tặng thầy cô").param("type", "CHI"))
                .andExpect(redirectedUrl("/admin/categories"));
        assertThat(categoryRepository.findById(created.getId()).orElseThrow().getName()).isEqualTo("Quà tặng thầy cô");

        // Tìm theo mã và theo tên
        Page<Category_24133033> byCode = page(mockMvc.perform(get("/admin/categories")
                .param("keyword", "qt").session(admin())).andReturn());
        assertThat(byCode.getContent()).extracting(Category_24133033::getCode).contains("QT");
        Page<Category_24133033> byName = page(mockMvc.perform(get("/admin/categories")
                .param("keyword", "thầy cô").session(admin())).andReturn());
        assertThat(byName.getContent()).extracting(Category_24133033::getCode).containsExactly("QT");

        // Xóa
        mockMvc.perform(post("/admin/categories/" + created.getId() + "/delete").session(admin()))
                .andExpect(redirectedUrl("/admin/categories"));
        assertThat(categoryRepository.existsById(created.getId())).isFalse();
    }

    @Test
    void khongXoaDuocDanhMucDangDung() throws Exception {
        Category_24133033 used = categoryRepository.findAll().stream()
                .filter(c -> c.getCode().equals("DQ")).findFirst().orElseThrow();
        mockMvc.perform(post("/admin/categories/" + used.getId() + "/delete").session(admin()))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(categoryRepository.existsById(used.getId())).isTrue();
    }

    @Test
    void duyetVaTuChoiDanhMucDeXuat() throws Exception {
        Category_24133033 pending = categoryRepository.findAll().stream()
                .filter(c -> c.getStatus() == ApprovalStatus_24133033.PENDING).findFirst().orElseThrow();
        mockMvc.perform(post("/admin/categories/" + pending.getId() + "/reject").session(admin()))
                .andExpect(flash().attributeExists("errorMessage"));
        mockMvc.perform(post("/admin/categories/" + pending.getId() + "/reject")
                        .param("rejectReason", "Trùng với danh mục đã có").session(admin()))
                .andExpect(redirectedUrl("/admin/categories"));
        Category_24133033 rejected = categoryRepository.findById(pending.getId()).orElseThrow();
        assertThat(rejected.getStatus()).isEqualTo(ApprovalStatus_24133033.REJECTED);
        assertThat(rejected.getRejectReason()).isEqualTo("Trùng với danh mục đã có");

        mockMvc.perform(post("/admin/categories/" + pending.getId() + "/approve").session(admin()))
                .andExpect(redirectedUrl("/admin/categories"));
        assertThat(categoryRepository.findById(pending.getId()).orElseThrow().getStatus())
                .isEqualTo(ApprovalStatus_24133033.APPROVED);
    }

    @Test
    void danhSachDanhMucPhanTrang10() throws Exception {
        Page<Category_24133033> page = page(mockMvc.perform(get("/admin/categories").session(admin()))
                .andExpect(status().isOk()).andReturn());
        assertThat(page.getSize()).isEqualTo(10);
    }
}
