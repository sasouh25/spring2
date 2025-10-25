package com.example.unifiedapi.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.*;

/**
 * Service for managing certificates including CRUD operations and type management
 */
@Service
public class CertificateManagementService {

    private static final Logger logger = LoggerFactory.getLogger(CertificateManagementService.class);

    @Autowired
    private CertificatePathService pathService;

    /**
     * Get all supported certificate types (simplified - no complex types)
     */
    public List<Map<String, String>> getSupportedTypes() {
        // Return empty list since we're not using types anymore
        return new ArrayList<>();
    }

    /**
     * List all certificates (no type filtering)
     */
    public List<String> listAllCertificates() throws IOException {
        return pathService.listCertificates();
    }

    /**
     * List certificates by type (for backward compatibility)
     */
    public List<String> listCertificates(String type) throws IOException {
        // Type parameter ignored - just return all certificates
        return pathService.listCertificates();
    }

    /**
     * Store a certificate
     */
    public String storeCertificate(String type, MultipartFile file) throws IOException {
        // Type parameter ignored
        return pathService.storeCertificate(type, file);
    }

    /**
     * Delete a certificate
     */
    public boolean deleteCertificate(String type, String filename) throws IOException {
        // Type parameter ignored
        return pathService.deleteCertificate(type, filename);
    }

    /**
     * Get certificate type information
     */
    public Map<String, Object> getCertificateTypeInfo(String type) {
        Map<String, Object> info = new HashMap<>();
        info.put("code", type);
        info.put("displayName", "All Certificates");
        info.put("description", "All certificate files in directory");
        
        try {
            List<String> certificates = listCertificates(type);
            info.put("count", certificates.size());
            info.put("certificates", certificates);
        } catch (IOException e) {
            info.put("count", 0);
            info.put("error", "Failed to count certificates: " + e.getMessage());
        }
        
        return info;
    }

    /**
     * Get detailed certificate information
     */
    public Map<String, Object> getCertificateInfo(String type, String filename) throws IOException {
        Map<String, Object> info = new HashMap<>();
        info.put("filename", filename);
        info.put("type", type);
        
        try {
            // Try to parse certificate details
            String certPath = pathService.resolveCertificatePath(filename);
            X509Certificate cert = loadCertificate(certPath);
            
            info.put("subject", cert.getSubjectX500Principal().getName());
            info.put("issuer", cert.getIssuerX500Principal().getName());
            info.put("serialNumber", cert.getSerialNumber().toString(16));
            info.put("validFrom", cert.getNotBefore());
            info.put("validTo", cert.getNotAfter());
            info.put("isValid", isValidCertificate(cert));
            info.put("isCA", cert.getBasicConstraints() != -1);
            
        } catch (Exception e) {
            info.put("parseError", e.getMessage());
            logger.debug("Failed to parse certificate {}: {}", filename, e.getMessage());
        }
        
        return info;
    }

    /**
     * Get certificate statistics
     */
    public Map<String, Object> getCertificateStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            List<String> allCerts = listAllCertificates();
            stats.put("totalCertificates", allCerts.size());
            
            // No type classification needed anymore
            stats.put("certificatesByType", Map.of("all", allCerts.size()));
            
            // Mock user statistics (replace with actual user service integration)
            stats.put("totalUsers", 0);
            stats.put("usersWithValidCertificates", 0);
            stats.put("usersWithInvalidCertificates", 0);
            stats.put("usersWithoutCertificates", 0);
            stats.put("certificateComplianceRate", 0.0);
            
        } catch (IOException e) {
            stats.put("error", "Failed to calculate statistics: " + e.getMessage());
        }
        
        return stats;
    }

    /**
     * Rename a certificate file
     */
    public boolean renameCertificate(String type, String oldFilename, String newFilename) throws IOException {
        return pathService.renameCertificate(type, oldFilename, newFilename);
    }

    /**
     * Copy a certificate file
     */
    public String copyCertificate(String type, String filename, String newFilename) throws IOException {
        return pathService.copyCertificate(type, filename, newFilename);
    }

    /**
     * Validate a certificate file and return detailed information
     */
    public Map<String, Object> validateCertificateFile(String type, String filename) throws IOException {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Get basic certificate info first
            Map<String, Object> certInfo = getCertificateInfo(type, filename);
            result.putAll(certInfo);
            
            // Add validation-specific information
            result.put("validationPerformed", true);
            result.put("validationTimestamp", new java.util.Date());
            
            // Check if certificate can be parsed (basic validation)
            if (certInfo.containsKey("parseError")) {
                result.put("validationStatus", "INVALID");
                result.put("validationMessage", "Certificate parsing failed: " + certInfo.get("parseError"));
            } else if (certInfo.containsKey("isValid") && (Boolean) certInfo.get("isValid")) {
                result.put("validationStatus", "VALID");
                result.put("validationMessage", "Certificate is valid and properly formatted");
            } else {
                result.put("validationStatus", "EXPIRED");
                result.put("validationMessage", "Certificate has expired or is not yet valid");
            }
            
            result.put("success", true);
            
        } catch (Exception e) {
            result.put("validationStatus", "ERROR");
            result.put("validationMessage", "Validation failed: " + e.getMessage());
            result.put("success", false);
        }
        
        return result;
    }

    /**
     * Get all users with certificates (mock implementation)
     */
    public List<Map<String, Object>> getAllUsersWithCertificates() {
        // This is a mock implementation
        // In a real application, this would integrate with your User service/repository
        List<Map<String, Object>> users = new ArrayList<>();
        
        // Mock user data
        Map<String, Object> mockUser = new HashMap<>();
        mockUser.put("id", 1L);
        mockUser.put("username", "testuser");
        mockUser.put("email", "test@example.com");
        mockUser.put("firstName", "Test");
        mockUser.put("lastName", "User");
        mockUser.put("companyName", "Test Company");
        mockUser.put("role", "USER");
        mockUser.put("createdAt", new Date());
        mockUser.put("lastLogin", new Date());
        
        // Mock certificate info
        Map<String, Object> certInfo = new HashMap<>();
        certInfo.put("certificatePath", "");
        certInfo.put("certificateExists", false);
        certInfo.put("isValid", false);
        mockUser.put("certificate", certInfo);
        
        users.add(mockUser);
        return users;
    }

    /**
     * Update user certificate path (mock implementation)
     */
    public boolean updateUserCertificatePath(Long userId, String certificatePath) {
        // Mock implementation - always return true
        // In a real application, this would update the user's certificate path in the database
        logger.info("Mock: Updating certificate path for user {} to {}", userId, certificatePath);
        return true;
    }

    /**
     * Get users grouped by certificate status (mock implementation)
     */
    public Map<String, List<Map<String, Object>>> getUsersByCertificateStatus() {
        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        
        List<Map<String, Object>> allUsers = getAllUsersWithCertificates();
        
        result.put("withValidCertificates", new ArrayList<>());
        result.put("withInvalidCertificates", new ArrayList<>());
        result.put("withoutCertificates", allUsers); // All mock users have no certificates
        
        return result;
    }

    /**
     * Load X.509 certificate from path
     */
    private X509Certificate loadCertificate(String certPath) throws CertificateException, IOException {
        try (java.io.FileInputStream fis = new java.io.FileInputStream(certPath)) {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            return (X509Certificate) cf.generateCertificate(fis);
        }
    }

    /**
     * Check if certificate is currently valid
     */
    private boolean isValidCertificate(X509Certificate cert) {
        try {
            cert.checkValidity();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
