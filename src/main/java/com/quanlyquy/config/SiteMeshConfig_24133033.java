package com.quanlyquy.config;

import org.sitemesh.builder.SiteMeshFilterBuilder;
import org.sitemesh.config.ConfigurableSiteMeshFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SiteMesh Decorator: trang dưới /admin/* dùng decorator của Admin, các trang còn lại dùng decorator của User.
 * Decorator chứa Header (menu) và Footer (Họ tên, MSSV, Mã đề).
 */
@Configuration
public class SiteMeshConfig_24133033 {

    @Bean
    public FilterRegistrationBean<ConfigurableSiteMeshFilter> siteMeshFilter() {
        ConfigurableSiteMeshFilter filter = new ConfigurableSiteMeshFilter() {
            @Override
            protected void applyCustomConfiguration(SiteMeshFilterBuilder builder) {
                // SiteMesh 3.3 tự thêm tiền tố /WEB-INF/decorators/ vào tên decorator
                builder.addDecoratorPath("/*", "user.jsp")
                        .addDecoratorPath("/admin/*", "admin.jsp")
                        .addExcludedPath("/css/*")
                        .addExcludedPath("/uploads/*")
                        .addExcludedPath("/h2-console/*");
            }
        };
        FilterRegistrationBean<ConfigurableSiteMeshFilter> registration = new FilterRegistrationBean<>(filter);
        registration.addUrlPatterns("/*");
        registration.setName("sitemesh");
        return registration;
    }
}
