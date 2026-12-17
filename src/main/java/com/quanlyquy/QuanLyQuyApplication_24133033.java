package com.quanlyquy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class QuanLyQuyApplication_24133033 extends SpringBootServletInitializer {

    /** Cho phép deploy file war lên Tomcat bên ngoài. */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(QuanLyQuyApplication_24133033.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(QuanLyQuyApplication_24133033.class, args);
    }
}
