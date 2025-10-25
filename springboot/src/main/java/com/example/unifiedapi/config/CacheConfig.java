package com.example.unifiedapi.config;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cache configuration for the application
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Autowired
    private CertificateValidationConfig certificateValidationConfig;

    /**
     * Configure cache manager with certificate validation cache
     */
    @Bean
    public CacheManager cacheManager() {
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();
        
        // Pre-create the certificateValidation cache
        cacheManager.setCacheNames(Arrays.asList("certificateValidation"));
        cacheManager.setAllowNullValues(false);
        
        return cacheManager;
    }
}
