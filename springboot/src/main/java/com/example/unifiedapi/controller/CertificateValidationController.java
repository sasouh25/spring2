package com.example.unifiedapi.controller;

import com.example.unifiedapi.model.CertificateValidationResult;
import com.example.unifiedapi.service.CertificateValidationService;
import com.example.unifiedapi.service.CertificatePathService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for certificate validation operations
 */
@RestController
@RequestMapping("/certificates/validation")
public class CertificateValidationController {

    @Autowired
    private CertificateValidationService validationService;

    @Autowired
    private CertificatePathService pathService;

    /**
     * Validate a certificate by path (form-data version)
     */
    @PostMapping(value = "/validate", consumes = {MediaType.APPLICATION_FORM_URLENCODED_VALUE, MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<Map<String, Object>> validateCertificateFormData(
            @RequestParam String certificatePath,
            @RequestParam(required = false, defaultValue = "false") Boolean checkRevocation) {
        return performValidation(certificatePath, checkRevocation);
    }

    /**
     * Validate a certificate by path (JSON version)
     */
    @PostMapping(value = "/validate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> validateCertificateJson(@RequestBody Map<String, Object> request) {
        String certificatePath = (String) request.get("certificatePath");
        Boolean checkRevocation = (Boolean) request.getOrDefault("checkRevocation", false);
        return performValidation(certificatePath, checkRevocation);
    }

    /**
     * Common validation logic
     */
    private ResponseEntity<Map<String, Object>> performValidation(String certificatePath, Boolean checkRevocation) {
        try {
            if (certificatePath == null || certificatePath.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Certificate path is required",
                    "success", false
                ));
            }

            // Resolve the certificate path
            String resolvedPath = pathService.resolveCertificatePath(certificatePath.trim());
            
            // Validate the certificate
            CertificateValidationResult result = validationService.validateCertificate(
                resolvedPath, 
                checkRevocation
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("certificatePath", certificatePath);
            response.put("resolvedPath", resolvedPath);
            response.put("validationResult", buildValidationResponse(result));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "error", "Validation failed: " + e.getMessage(),
                "success", false
            ));
        }
    }

    /**
     * Validate certificate path format
     */
    @PostMapping("/validate-path")
    public ResponseEntity<Map<String, Object>> validateCertificatePath(@RequestBody Map<String, String> request) {
        try {
            String certificatePath = request.get("certificatePath");
            
            if (certificatePath == null || certificatePath.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "valid", false,
                    "error", "Certificate path is required"
                ));
            }

            boolean isValidPath = pathService.isValidCertificatePath(certificatePath);
            Map<String, Object> response = new HashMap<>();
            response.put("valid", isValidPath);
            response.put("certificatePath", certificatePath);
            
            if (isValidPath) {
                try {
                    String resolvedPath = pathService.resolveCertificatePath(certificatePath);
                    response.put("resolvedPath", resolvedPath);
                    response.put("exists", true);
                } catch (Exception e) {
                    response.put("exists", false);
                    response.put("error", "Path format is valid but file not found: " + e.getMessage());
                }
            } else {
                response.put("error", "Invalid certificate file extension. Supported: .crt, .cer, .pem, .p12, .pfx");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "valid", false,
                "error", "Path validation failed: " + e.getMessage()
            ));
        }
    }

    /**
     * Get available certificates
     */
    @GetMapping("/available")
    public ResponseEntity<Map<String, Object>> getAvailableCertificates() {
        try {
            String[] certificates = pathService.getAvailableCertificates();
            
            Map<String, Object> response = new HashMap<>();
            response.put("certificates", certificates);
            response.put("count", certificates.length);
            response.put("success", true);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "error", "Failed to get available certificates: " + e.getMessage(),
                "success", false
            ));
        }
    }

    /**
     * Quick validation status check
     */
    @GetMapping("/status/{filename}")
    public ResponseEntity<Map<String, Object>> getValidationStatus(@PathVariable String filename) {
        try {
            String resolvedPath = pathService.resolveCertificatePath(filename);
            CertificateValidationResult result = validationService.validateCertificate(resolvedPath, false);

            Map<String, Object> response = new HashMap<>();
            response.put("filename", filename);
            response.put("status", result.getStatus());
            response.put("valid", result.isValid());
            response.put("expired", result.isExpired());
            response.put("subject", result.getSubject());
            response.put("notAfter", result.getNotAfter());
            response.put("success", true);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "filename", filename,
                "status", "ERROR",
                "error", e.getMessage(),
                "success", false
            ));
        }
    }

    /**
     * Build validation response from result
     */
    private Map<String, Object> buildValidationResponse(CertificateValidationResult result) {
        Map<String, Object> response = new HashMap<>();
        
        // Basic information
        response.put("status", result.getStatus());
        response.put("valid", result.isValid());
        response.put("expired", result.isExpired());
        response.put("revoked", result.isRevoked());
        response.put("validationTimestamp", result.getValidationTimestamp());
        
        // Certificate details
        response.put("subject", result.getSubject());
        response.put("issuer", result.getIssuer());
        response.put("serialNumber", result.getSerialNumber());
        response.put("notBefore", result.getNotBefore());
        response.put("notAfter", result.getNotAfter());
        
        // Chain information
        response.put("chainValid", result.isChainValid());
        response.put("chainLength", result.getChainLength());
        response.put("chainDetails", result.getChainDetails());
        response.put("trustedRoot", result.getTrustedRoot());
        
        // Key usage
        response.put("keyUsage", result.getKeyUsage());
        
        // Revocation information
        if (result.isOcspChecked()) {
            response.put("ocspStatus", result.getOcspStatus());
            response.put("ocspUrl", result.getOcspUrl());
        }
        
        if (result.isCrlChecked()) {
            response.put("crlStatus", result.getCrlStatus());
            response.put("crlUrls", result.getCrlUrls());
        }
        
        if (result.getRevocationReason() != null) {
            response.put("revocationReason", result.getRevocationReason());
        }
        
        // Messages
        response.put("errors", result.getErrors());
        response.put("warnings", result.getWarnings());
        response.put("info", result.getInfo());
        
        return response;
    }
}