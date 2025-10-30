package com.virtuehire;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class VirtueHireApplication implements WebMvcConfigurer {

    public static void main(String[] args) {
        SpringApplication.run(VirtueHireApplication.class, args);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
       
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/");

       
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("C:\\Users\\aswin\\Downloads\\virtuehire-backend\\virtuehire-backend Divyadarshini\\uploads");
    }
}
