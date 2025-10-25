package com.example.unifiedapi.service;

import com.example.unifiedapi.entity.User;
import com.example.unifiedapi.model.CertificateValidationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

/**
 * Service for validating digital signatures and certificates before signing process
 * Integrates with CertificateValidationService for certificate validation
 */
@Service
public class SignatureValidationService {

    private static final Logger logger = LoggerFactory.getLogger(SignatureValidationService.class);

    @Autowired
    private CertificateValidationService certificateValidationService;

    @Autowired
    private UserCredentialsService userCredentialsService;
    
    @Autowired
    private CertificatePathService certificatePathService;

    /**
     * Validates user certificate before signing process
     */
    public SignatureValidationResult validateUserCertificateForSigning(User user) {
        SignatureValidationResult result = new SignatureValidationResult();
        result.setValidationTimestamp(new Date());
        result.setUserId(user.getId());

        try {
            // Get user certificate path from UserCredentialsService
            String userProvidedPath = userCredentialsService.getCertificatePath(user);
            
            // Resolve certificate path using CertificatePathService
            String certificatePath;
            try {
                certificatePath = certificatePathService.resolveCertificatePath(userProvidedPath);
            } catch (IllegalArgumentException e) {
                result.setValid(false);
                result.addError("Certificate resolution failed: " + e.getMessage());
                result.setStatus("CERTIFICATE_NOT_FOUND");
                return result;
            }
            
            if (certificatePath == null || certificatePath.trim().isEmpty()) {
                result.setValid(false);
                result.addError("No certificate path could be resolved for user");
                result.setStatus("NO_CERTIFICATE");
                return result;
            }

            // Verify the resolved certificate file exists and is readable
            Path certPath = Paths.get(certificatePath);
            if (!Files.exists(certPath)) {
                result.setValid(false);
                result.addError("Resolved certificate file not found: " + certificatePath);
                result.setStatus("CERTIFICATE_NOT_FOUND");
                return result;
            }
            
            if (!Files.isReadable(certPath)) {
                result.setValid(false);
                result.addError("Certificate file is not readable: " + certificatePath);
                result.setStatus("CERTIFICATE_NOT_READABLE");
                return result;
            }

            // Validate certificate using CertificateValidationService
            CertificateValidationResult certValidation = certificateValidationService.validateCertificate(
                certificatePath, true); // Enable revocation checks

            result.setCertificateValidationResult(certValidation);
            result.setCertificatePath(certificatePath);

            // Check certificate validation results
            if (!certValidation.isValid()) {
                result.setValid(false);
                result.addError("Certificate validation failed");
                result.setStatus("CERTIFICATE_INVALID");
                return result;
            }

            if (certValidation.isRevoked()) {
                result.setValid(false);
                result.addError("Certificate is revoked");
                result.setStatus("CERTIFICATE_REVOKED");
                return result;
            }

            if (certValidation.isExpired()) {
                result.setValid(false);
                result.addError("Certificate has expired");
                result.setStatus("CERTIFICATE_EXPIRED");
                return result;
            }

            // Check key usage for digital signature
            if (!hasDigitalSignatureKeyUsage(certValidation)) {
                result.setValid(false);
                result.addError("Certificate does not have digital signature key usage");
                result.setStatus("INVALID_KEY_USAGE");
                return result;
            }

            // All validations passed
            result.setValid(true);
            result.setStatus("VALID");
            result.addInfo("Certificate is valid for digital signing");

            // Add warnings if any
            if (certValidation.getWarnings() != null && !certValidation.getWarnings().isEmpty()) {
                result.getWarnings().addAll(certValidation.getWarnings());
            }

        } catch (Exception e) {
            logger.error("Error validating user certificate for signing: {}", e.getMessage(), e);
            result.setValid(false);
            result.addError("Validation error: " + e.getMessage());
            result.setStatus("VALIDATION_ERROR");
        }

        return result;
    }

    /**
     * Validates a signed XML document by checking for signature elements
     */
    public XMLValidationResult validateSignedXmlDocument(String documentPath) {
        XMLValidationResult result = new XMLValidationResult();
        result.setValidationTimestamp(new Date());
        result.setDocumentPath(documentPath);

        try {
            // Read and parse XML document
            Path path = Paths.get(documentPath);
            if (!Files.exists(path)) {
                result.setValid(false);
                result.addError("Document file not found: " + documentPath);
                result.setStatus("FILE_NOT_FOUND");
                return result;
            }

            byte[] xmlBytes = Files.readAllBytes(path);
            result = validateSignedXmlDocument(xmlBytes, documentPath);

        } catch (Exception e) {
            logger.error("Error validating signed XML document: {}", e.getMessage(), e);
            result.setValid(false);
            result.addError("XML validation error: " + e.getMessage());
            result.setStatus("VALIDATION_ERROR");
        }

        return result;
    }

    /**
     * Validates a signed XML document from byte array
     */
    public XMLValidationResult validateSignedXmlDocument(byte[] documentBytes, String filename) {
        XMLValidationResult result = new XMLValidationResult();
        result.setValidationTimestamp(new Date());
        result.setDocumentPath(filename);

        try {
            // Parse XML document
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(documentBytes));

            // Check for XML signature elements
            NodeList signatureNodes = doc.getElementsByTagNameNS("http://www.w3.org/2000/09/xmldsig#", "Signature");
            
            if (signatureNodes.getLength() == 0) {
                result.setValid(false);
                result.addError("No XML signatures found in document");
                result.setStatus("NO_SIGNATURES");
                return result;
            }

            result.setSignatureCount(signatureNodes.getLength());
            result.setValid(true);
            result.setStatus("SIGNATURES_FOUND");
            result.addInfo("Found " + signatureNodes.getLength() + " XML signature(s) in document");

            // Basic validation - check if signature elements have required child elements
            for (int i = 0; i < signatureNodes.getLength(); i++) {
                org.w3c.dom.Element sigElement = (org.w3c.dom.Element) signatureNodes.item(i);
                
                // Check for SignedInfo element
                NodeList signedInfoNodes = sigElement.getElementsByTagNameNS("http://www.w3.org/2000/09/xmldsig#", "SignedInfo");
                if (signedInfoNodes.getLength() == 0) {
                    result.addWarning("Signature " + (i + 1) + " missing SignedInfo element");
                }
                
                // Check for SignatureValue element
                NodeList signatureValueNodes = sigElement.getElementsByTagNameNS("http://www.w3.org/2000/09/xmldsig#", "SignatureValue");
                if (signatureValueNodes.getLength() == 0) {
                    result.addWarning("Signature " + (i + 1) + " missing SignatureValue element");
                }
                
                // Check for KeyInfo element
                NodeList keyInfoNodes = sigElement.getElementsByTagNameNS("http://www.w3.org/2000/09/xmldsig#", "KeyInfo");
                if (keyInfoNodes.getLength() == 0) {
                    result.addWarning("Signature " + (i + 1) + " missing KeyInfo element");
                }
            }

        } catch (Exception e) {
            logger.error("Error validating signed XML document: {}", e.getMessage(), e);
            result.setValid(false);
            result.addError("XML parsing error: " + e.getMessage());
            result.setStatus("VALIDATION_ERROR");
        }

        return result;
    }


    /**
     * Check if certificate has digital signature key usage
     */
    private boolean hasDigitalSignatureKeyUsage(CertificateValidationResult certValidation) {
        List<String> keyUsage = certValidation.getKeyUsage();
        return keyUsage != null && keyUsage.contains("Digital Signature");
    }

    // Inner classes for validation results

    /**
     * Result of signature validation process
     */
    public static class SignatureValidationResult {
        private boolean valid = false;
        private String status;
        private Date validationTimestamp;
        private Long userId;
        private String certificatePath;
        private CertificateValidationResult certificateValidationResult;
        private List<String> errors = new ArrayList<>();
        private List<String> warnings = new ArrayList<>();
        private List<String> info = new ArrayList<>();

        // Getters and setters
        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public Date getValidationTimestamp() { return validationTimestamp; }
        public void setValidationTimestamp(Date validationTimestamp) { this.validationTimestamp = validationTimestamp; }
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public String getCertificatePath() { return certificatePath; }
        public void setCertificatePath(String certificatePath) { this.certificatePath = certificatePath; }
        
        public CertificateValidationResult getCertificateValidationResult() { return certificateValidationResult; }
        public void setCertificateValidationResult(CertificateValidationResult certificateValidationResult) { 
            this.certificateValidationResult = certificateValidationResult; 
        }
        
        public List<String> getErrors() { return errors; }
        public void addError(String error) { this.errors.add(error); }
        
        public List<String> getWarnings() { return warnings; }
        public void addWarning(String warning) { this.warnings.add(warning); }
        
        public List<String> getInfo() { return info; }
        public void addInfo(String info) { this.info.add(info); }
    }

    /**
     * Result of XML signature validation
     */
    public static class XMLValidationResult {
        private boolean valid = false;
        private String status;
        private Date validationTimestamp;
        private String documentPath;
        private int signatureCount = 0;
        private List<String> errors = new ArrayList<>();
        private List<String> warnings = new ArrayList<>();
        private List<String> info = new ArrayList<>();

        // Getters and setters
        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public Date getValidationTimestamp() { return validationTimestamp; }
        public void setValidationTimestamp(Date validationTimestamp) { this.validationTimestamp = validationTimestamp; }
        
        public String getDocumentPath() { return documentPath; }
        public void setDocumentPath(String documentPath) { this.documentPath = documentPath; }
        
        public int getSignatureCount() { return signatureCount; }
        public void setSignatureCount(int signatureCount) { this.signatureCount = signatureCount; }
        
        public List<String> getErrors() { return errors; }
        public void addError(String error) { this.errors.add(error); }
        
        public List<String> getWarnings() { return warnings; }
        public void addWarning(String warning) { this.warnings.add(warning); }
        
        public List<String> getInfo() { return info; }
        public void addInfo(String info) { this.info.add(info); }
    }

}
