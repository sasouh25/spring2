package com.example.unifiedapi.service;

import com.example.unifiedapi.model.CertificateValidationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

/**
 * Enhanced Certificate Management Service with validation capabilities
 * Add these methods to your existing CertificateManagementService class
 */
@Service
public class CertificateManagementServiceEnhancement {

    private static final Logger logger = LoggerFactory.getLogger(CertificateManagementServiceEnhancement.class);

    @Autowired
    private CertificateValidationService validationService;

    @Autowired
    private CertificatePathService pathService;

    @Autowired
    private CertificateManagementService managementService;

    // Add these methods to your existing CertificateManagementService

    /**
     * Validates a certificate and returns detailed information
     */
    public Map<String, Object> validateAndGetCertificateInfo(String type, String filename, boolean checkRevocation) 
            throws IOException {
        
        // Get certificate path
        String certPath = resolveCertificatePath(type, filename);
        
        // Perform validation
        CertificateValidationResult result = validationService.validateCertificate(certPath, checkRevocation);
        
        // Build response
        Map<String, Object> info = new HashMap<>();
        info.put("filename", filename);
        info.put("type", type);
        info.put("path", certPath);
        info.put("validationStatus", result.getStatus());
        info.put("isValid", result.isValid());
        info.put("isRevoked", result.isRevoked());
        info.put("subject", result.getSubject());
        info.put("issuer", result.getIssuer());
        info.put("serialNumber", result.getSerialNumber());
        info.put("notBefore", result.getNotBefore());
        info.put("notAfter", result.getNotAfter());
        info.put("chainValid", result.isChainValid());
        info.put("chainLength", result.getChainLength());
        
        if (result.isOcspChecked()) {
            info.put("ocspStatus", result.getOcspStatus());
            info.put("ocspUrl", result.getOcspUrl());
        }
        
        if (result.isCrlChecked()) {
            info.put("crlStatus", result.getCrlStatus());
            info.put("crlUrls", result.getCrlUrls());
        }
        
        info.put("errors", result.getErrors());
        info.put("warnings", result.getWarnings());
        
        return info;
    }

    /**
     * Lists all certificates with their validation status
     */
    public List<Map<String, Object>> listCertificatesWithValidation(String type, boolean checkRevocation) 
            throws IOException {
        
        List<String> files = pathService.listCertificates(type);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (String filename : files) {
            try {
                Map<String, Object> certInfo = new HashMap<>();
                certInfo.put("filename", filename);
                certInfo.put("type", type);
                
                // Try to validate
                String certPath = resolveCertificatePath(type, filename);
                CertificateValidationResult validation = validationService.validateCertificate(
                    certPath, 
                    checkRevocation
                );
                
                certInfo.put("status", validation.getStatus());
                certInfo.put("valid", validation.isValid());
                certInfo.put("expired", validation.isExpired());
                certInfo.put("revoked", validation.isRevoked());
                certInfo.put("subject", validation.getSubject());
                certInfo.put("notAfter", validation.getNotAfter());
                
                result.add(certInfo);
                
            } catch (Exception e) {
                Map<String, Object> certInfo = new HashMap<>();
                certInfo.put("filename", filename);
                certInfo.put("type", type);
                certInfo.put("status", "ERROR");
                certInfo.put("error", e.getMessage());
                result.add(certInfo);
            }
        }
        
        return result;
    }

    /**
     * Validates certificate before storing it
     */
    public Map<String, Object> storeCertificateWithValidation(String type, MultipartFile file, boolean requireValid) 
            throws IOException {
        
        Map<String, Object> result = new HashMap<>();
        
        // Store the certificate first
        String filename = pathService.storeCertificate(type, file);
        result.put("filename", filename);
        result.put("stored", true);
        
        try {
            // Validate the stored certificate
            String certPath = resolveCertificatePath(type, filename);
            CertificateValidationResult validation = validationService.validateCertificate(certPath, true);
            
            result.put("validationStatus", validation.getStatus());
            result.put("valid", validation.isValid());
            result.put("revoked", validation.isRevoked());
            result.put("subject", validation.getSubject());
            result.put("issuer", validation.getIssuer());
            result.put("notBefore", validation.getNotBefore());
            result.put("notAfter", validation.getNotAfter());
            result.put("errors", validation.getErrors());
            result.put("warnings", validation.getWarnings());
            
            // If requireValid is true and certificate is not valid, delete it
            if (requireValid && (!validation.isValid() || validation.isRevoked())) {
                pathService.deleteCertificate(type, filename);
                result.put("stored", false);
                result.put("deleted", true);
                result.put("reason", "Certificate validation failed");
            }
            
        } catch (Exception e) {
            logger.error("Failed to validate stored certificate: {}", e.getMessage());
            result.put("validationError", e.getMessage());
        }
        
        return result;
    }

    /**
     * Gets certificate statistics including validation status
     */
    public Map<String, Object> getCertificateStatisticsWithValidation() throws IOException {
        Map<String, Object> stats = new HashMap<>();
        
        List<String> allCerts = pathService.listCertificates();
        stats.put("totalCertificates", allCerts.size());
        
        int validCount = 0;
        int invalidCount = 0;
        int expiredCount = 0;
        int revokedCount = 0;
        int errorCount = 0;
        
        List<Map<String, Object>> expiringSoon = new ArrayList<>();
        Date now = new Date();
        long thirtyDaysMs = 30L * 24 * 60 * 60 * 1000;
        
        for (String filename : allCerts) {
            try {
                String certPath = resolveCertificatePath(null, filename);
                CertificateValidationResult validation = validationService.validateCertificate(certPath, false);
                
                if ("VALID".equals(validation.getStatus())) {
                    validCount++;
                    
                    // Check if expiring soon
                    if (validation.getNotAfter() != null) {
                        long timeToExpiry = validation.getNotAfter().getTime() - now.getTime();
                        if (timeToExpiry > 0 && timeToExpiry < thirtyDaysMs) {
                            Map<String, Object> expiring = new HashMap<>();
                            expiring.put("filename", filename);
                            expiring.put("subject", validation.getSubject());
                            expiring.put("expiryDate", validation.getNotAfter());
                            expiring.put("daysRemaining", timeToExpiry / (24 * 60 * 60 * 1000));
                            expiringSoon.add(expiring);
                        }
                    }
                } else if ("REVOKED".equals(validation.getStatus())) {
                    revokedCount++;
                } else if (validation.isExpired()) {
                    expiredCount++;
                } else {
                    invalidCount++;
                }
                
            } catch (Exception e) {
                errorCount++;
                logger.debug("Error validating certificate {}: {}", filename, e.getMessage());
            }
        }
        
        stats.put("validCertificates", validCount);
        stats.put("invalidCertificates", invalidCount);
        stats.put("expiredCertificates", expiredCount);
        stats.put("revokedCertificates", revokedCount);
        stats.put("errorCertificates", errorCount);
        stats.put("expiringSoon", expiringSoon);
        stats.put("expiringSoonCount", expiringSoon.size());
        
        return stats;
    }

    /**
     * Validates all user certificates and returns their status
     */
    public Map<String, Object> validateAllUserCertificates() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Map<String, Object>> allUsers = getAllUsersWithCertificates();
            List<Map<String, Object>> userValidations = new ArrayList<>();
            
            int validCount = 0;
            int invalidCount = 0;
            int revokedCount = 0;
            
            for (Map<String, Object> user : allUsers) {
                Map<String, Object> userValidation = new HashMap<>();
                userValidation.put("userId", user.get("id"));
                userValidation.put("username", user.get("username"));
                
                String certPath = (String) user.get("certificatePath");
                
                if (certPath != null && !certPath.trim().isEmpty()) {
                    try {
                        CertificateValidationResult validation = validationService.validateCertificate(
                            certPath, 
                            true
                        );
                        
                        userValidation.put("status", validation.getStatus());
                        userValidation.put("valid", validation.isValid());
                        userValidation.put("revoked", validation.isRevoked());
                        userValidation.put("subject", validation.getSubject());
                        userValidation.put("notAfter", validation.getNotAfter());
                        userValidation.put("errors", validation.getErrors());
                        
                        if ("VALID".equals(validation.getStatus())) {
                            validCount++;
                        } else if ("REVOKED".equals(validation.getStatus())) {
                            revokedCount++;
                        } else {
                            invalidCount++;
                        }
                        
                    } catch (Exception e) {
                        userValidation.put("status", "ERROR");
                        userValidation.put("error", e.getMessage());
                        invalidCount++;
                    }
                } else {
                    userValidation.put("status", "NO_CERTIFICATE");
                }
                
                userValidations.add(userValidation);
            }
            
            result.put("users", userValidations);
            result.put("summary", Map.of(
                "total", allUsers.size(),
                "valid", validCount,
                "invalid", invalidCount,
                "revoked", revokedCount
            ));
            result.put("success", true);
            
        } catch (Exception e) {
            result.put("error", "Failed to validate user certificates: " + e.getMessage());
            result.put("success", false);
        }
        
        return result;
    }

    /**
     * Helper method to resolve certificate path
     */
    private String resolveCertificatePath(String type, String filename) {
        // Use your existing logic to resolve paths
        // This is a simplified version
        return pathService.resolveCertificatePath(filename);
    }

    /**
     * Get all users with certificates using the management service
     */
    private List<Map<String, Object>> getAllUsersWithCertificates() {
        return managementService.getAllUsersWithCertificates();
    }
}