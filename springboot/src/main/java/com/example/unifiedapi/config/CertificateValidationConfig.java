package com.example.unifiedapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for certificate validation
 */
@Configuration
@ConfigurationProperties(prefix = "certificate.validation")
public class CertificateValidationConfig {

    /**
     * Enable/disable OCSP checking
     */
    private boolean ocspEnabled = true;

    /**
     * Enable/disable CRL checking
     */
    private boolean crlEnabled = true;

    /**
     * OCSP request timeout in milliseconds
     */
    private int ocspTimeout = 10000;

    /**
     * CRL download timeout in milliseconds
     */
    private int crlTimeout = 15000;

    /**
     * Enable/disable chain validation
     */
    private boolean chainValidationEnabled = true;

    /**
     * Path to custom trust store (optional)
     */
    private String trustStorePath;

    /**
     * Trust store password
     */
    private String trustStorePassword = "changeit";

    /**
     * Trust store type (JKS, PKCS12, etc.)
     */
    private String trustStoreType = "JKS";

    /**
     * Maximum certificate chain depth
     */
    private int maxChainDepth = 5;

    /**
     * Enable/disable automatic certificate validation on upload
     */
    private boolean validateOnUpload = true;

    /**
     * Require certificates to be valid when uploading
     */
    private boolean requireValidOnUpload = false;

    /**
     * Days before expiry to trigger warning
     */
    private int expiryWarningDays = 30;

    /**
     * Enable/disable caching of validation results
     */
    private boolean cacheValidationResults = true;

    /**
     * Cache TTL in seconds
     */
    private long cacheTtlSeconds = 3600;

    // Getters and Setters

    public boolean isOcspEnabled() {
        return ocspEnabled;
    }

    public void setOcspEnabled(boolean ocspEnabled) {
        this.ocspEnabled = ocspEnabled;
    }

    public boolean isCrlEnabled() {
        return crlEnabled;
    }

    public void setCrlEnabled(boolean crlEnabled) {
        this.crlEnabled = crlEnabled;
    }

    public int getOcspTimeout() {
        return ocspTimeout;
    }

    public void setOcspTimeout(int ocspTimeout) {
        this.ocspTimeout = ocspTimeout;
    }

    public int getCrlTimeout() {
        return crlTimeout;
    }

    public void setCrlTimeout(int crlTimeout) {
        this.crlTimeout = crlTimeout;
    }

    public boolean isChainValidationEnabled() {
        return chainValidationEnabled;
    }

    public void setChainValidationEnabled(boolean chainValidationEnabled) {
        this.chainValidationEnabled = chainValidationEnabled;
    }

    public String getTrustStorePath() {
        return trustStorePath;
    }

    public void setTrustStorePath(String trustStorePath) {
        this.trustStorePath = trustStorePath;
    }

    public String getTrustStorePassword() {
        return trustStorePassword;
    }

    public void setTrustStorePassword(String trustStorePassword) {
        this.trustStorePassword = trustStorePassword;
    }

    public String getTrustStoreType() {
        return trustStoreType;
    }

    public void setTrustStoreType(String trustStoreType) {
        this.trustStoreType = trustStoreType;
    }

    public int getMaxChainDepth() {
        return maxChainDepth;
    }

    public void setMaxChainDepth(int maxChainDepth) {
        this.maxChainDepth = maxChainDepth;
    }

    public boolean isValidateOnUpload() {
        return validateOnUpload;
    }

    public void setValidateOnUpload(boolean validateOnUpload) {
        this.validateOnUpload = validateOnUpload;
    }

    public boolean isRequireValidOnUpload() {
        return requireValidOnUpload;
    }

    public void setRequireValidOnUpload(boolean requireValidOnUpload) {
        this.requireValidOnUpload = requireValidOnUpload;
    }

    public int getExpiryWarningDays() {
        return expiryWarningDays;
    }

    public void setExpiryWarningDays(int expiryWarningDays) {
        this.expiryWarningDays = expiryWarningDays;
    }

    public boolean isCacheValidationResults() {
        return cacheValidationResults;
    }

    public void setCacheValidationResults(boolean cacheValidationResults) {
        this.cacheValidationResults = cacheValidationResults;
    }

    public long getCacheTtlSeconds() {
        return cacheTtlSeconds;
    }

    public void setCacheTtlSeconds(long cacheTtlSeconds) {
        this.cacheTtlSeconds = cacheTtlSeconds;
    }
}