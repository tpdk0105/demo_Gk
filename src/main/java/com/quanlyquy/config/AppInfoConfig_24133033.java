package com.quanlyquy.config;

import jakarta.servlet.ServletContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Đưa thông tin sinh viên vào application scope để Footer của các decorator hiển thị. */
@Configuration
public class AppInfoConfig_24133033 {

    @Bean
    public ServletContextInitializer studentInfoInitializer(@Value("${app.student.name}") String studentName,
                                                            @Value("${app.student.id}") String studentId,
                                                            @Value("${app.exam.code}") String examCode) {
        return (ServletContext servletContext) -> {
            servletContext.setAttribute("studentName", studentName);
            servletContext.setAttribute("studentId", studentId);
            servletContext.setAttribute("examCode", examCode);
        };
    }
}
