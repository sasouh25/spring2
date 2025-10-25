package com.example.unifiedapi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    @Value("${cors.allowed-methods}")
    private String allowedMethods;

    @Value("${cors.allowed-headers}")
    private String allowedHeaders;

    // CORS configuration disabled - using SecurityConfig CORS instead
    // @Override
    // public void addCorsMappings(CorsRegistry registry) {
    //     registry.addMapping("/**")
    //             .allowedOriginPatterns("*")
    //             .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD", "PATCH")
    //             .allowedHeaders("*")
    //             .allowCredentials(false)
    //             .maxAge(3600);
    // }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Enable static resource handling
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/");

        // Admin panel resources with API context path
        registry.addResourceHandler("/api/v1/admin/**")
                .addResourceLocations("classpath:/static/admin/")
                .setCachePeriod(3600);

        // Admin panel CSS and JS resources with API context path
        registry.addResourceHandler("/api/v1/admin/css/**")
                .addResourceLocations("classpath:/static/admin/css/");

        registry.addResourceHandler("/api/v1/admin/js/**")
                .addResourceLocations("classpath:/static/admin/js/");

        // General static resources
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/");

        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/");

        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/images/");

        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");

        // Explicitly set order to ensure API endpoints have higher priority
        registry.setOrder(Integer.MAX_VALUE);
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
