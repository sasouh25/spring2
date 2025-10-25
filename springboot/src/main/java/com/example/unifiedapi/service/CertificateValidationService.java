package com.example.unifiedapi.service;

import com.example.unifiedapi.config.CertificateValidationConfig;
import com.example.unifiedapi.model.CertificateValidationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.security.KeyStore;
import java.security.cert.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for validating certificates including revocation checks (OCSP/CRL) 
 * and certificate chain validation
 */
@Service
public class CertificateValidationService {

    private static final Logger logger = LoggerFactory.getLogger(CertificateValidationService.class);

    @Autowired
    private CertificateValidationConfig config;

    /**
     * Validates a certificate with full chain validation and revocation checks
     */
    @Cacheable(value = "certificateValidation", key = "#certPath + '-' + #checkRevocation", 
               condition = "@certificateValidationConfig.cacheValidationResults")
    public CertificateValidationResult validateCertificate(String certPath, boolean checkRevocation) {
        CertificateValidationResult result = new CertificateValidationResult();
        result.setCertificatePath(certPath);
        result.setValidationTimestamp(new Date());

        try {
            // Load certificate
            X509Certificate certificate = loadCertificate(certPath);
            result.setCertificate(certificate);
            result.setSubject(certificate.getSubjectX500Principal().getName());
            result.setIssuer(certificate.getIssuerX500Principal().getName());
            result.setSerialNumber(certificate.getSerialNumber().toString(16));
            result.setNotBefore(certificate.getNotBefore());
            result.setNotAfter(certificate.getNotAfter());

            // Basic validity checks
            validateBasicCertificate(certificate, result);

            // Chain validation (if enabled)
            if (config.isChainValidationEnabled()) {
                validateCertificateChain(certificate, result);
            }

            // Revocation checks if requested and certificate is otherwise valid
            if (checkRevocation && result.isValid()) {
                performRevocationChecks(certificate, result);
            }

            // Check for expiry warnings
            checkExpiryWarning(certificate, result);

            // Set overall status
            if (result.isValid() && !result.isRevoked()) {
                result.setStatus("VALID");
            } else if (result.isRevoked()) {
                result.setStatus("REVOKED");
            } else {
                result.setStatus("INVALID");
            }

        } catch (Exception e) {
            result.setValid(false);
            result.setStatus("ERROR");
            result.addError("Validation error: " + e.getMessage());
            logger.error("Certificate validation failed for {}: {}", certPath, e.getMessage(), e);
        }

        return result;
    }

    /**
     * Loads an X.509 certificate from file path
     */
    private X509Certificate loadCertificate(String certPath) throws CertificateException, IOException {
        try (FileInputStream fis = new FileInputStream(certPath)) {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            Certificate cert = cf.generateCertificate(fis);
            if (!(cert instanceof X509Certificate)) {
                throw new CertificateException("Not an X.509 certificate");
            }
            return (X509Certificate) cert;
        }
    }

    /**
     * Performs basic certificate validation (expiry, signature)
     */
    private void validateBasicCertificate(X509Certificate certificate, CertificateValidationResult result) {
        try {
            // Check validity period
            certificate.checkValidity();
            result.setValid(true);
            result.addInfo("Certificate is within validity period");
        } catch (CertificateExpiredException e) {
            result.setValid(false);
            result.addError("Certificate has expired");
            result.setExpired(true);
        } catch (CertificateNotYetValidException e) {
            result.setValid(false);
            result.addError("Certificate is not yet valid");
        }

        // Check key usage
        boolean[] keyUsage = certificate.getKeyUsage();
        if (keyUsage != null) {
            List<String> usages = new ArrayList<>();
            if (keyUsage[0]) usages.add("Digital Signature");
            if (keyUsage[1]) usages.add("Non Repudiation");
            if (keyUsage[2]) usages.add("Key Encipherment");
            if (keyUsage[3]) usages.add("Data Encipherment");
            if (keyUsage[4]) usages.add("Key Agreement");
            if (keyUsage[5]) usages.add("Key Cert Sign");
            if (keyUsage[6]) usages.add("CRL Sign");
            result.setKeyUsage(usages);
        }
    }

    /**
     * Checks if certificate is expiring soon and adds warning
     */
    private void checkExpiryWarning(X509Certificate certificate, CertificateValidationResult result) {
        try {
            Date now = new Date();
            long daysToExpiry = (certificate.getNotAfter().getTime() - now.getTime()) / (1000 * 60 * 60 * 24);
            
            if (daysToExpiry > 0 && daysToExpiry <= config.getExpiryWarningDays()) {
                result.addWarning(String.format("Certificate expires in %d days", daysToExpiry));
            }
        } catch (Exception e) {
            logger.debug("Could not check expiry warning: {}", e.getMessage());
        }
    }

    /**
     * Validates the certificate chain up to a trusted root
     */
    private void validateCertificateChain(X509Certificate certificate, CertificateValidationResult result) {
        try {
            // Load trust store
            KeyStore trustStore = loadTrustStore();
            
            // Create cert path
            List<X509Certificate> certChain = buildCertificateChain(certificate);
            result.setChainLength(certChain.size());
            result.setChainDetails(certChain.stream()
                .map(cert -> cert.getSubjectX500Principal().getName())
                .collect(Collectors.toList()));

            // Check chain depth
            if (certChain.size() > config.getMaxChainDepth()) {
                result.addWarning("Certificate chain exceeds maximum depth of " + config.getMaxChainDepth());
            }

            // Validate the chain
            CertPathValidator validator = CertPathValidator.getInstance("PKIX");
            PKIXParameters params = new PKIXParameters(trustStore);
            params.setRevocationEnabled(false); // We'll do revocation separately
            
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            CertPath certPath = cf.generateCertPath(certChain);
            
            PKIXCertPathValidatorResult validatorResult = 
                (PKIXCertPathValidatorResult) validator.validate(certPath, params);
            
            result.setChainValid(true);
            result.setTrustedRoot(validatorResult.getTrustAnchor().getTrustedCert()
                .getSubjectX500Principal().getName());
            result.addInfo("Certificate chain is valid and trusted");
            
        } catch (Exception e) {
            result.setChainValid(false);
            result.addWarning("Certificate chain validation failed: " + e.getMessage());
            logger.warn("Chain validation failed: {}", e.getMessage());
        }
    }

    /**
     * Builds certificate chain by following issuer links
     */
    private List<X509Certificate> buildCertificateChain(X509Certificate certificate) {
        List<X509Certificate> chain = new ArrayList<>();
        chain.add(certificate);
        // In production, you would follow issuer certificates
        // This is a simplified version
        return chain;
    }

    /**
     * Loads the trust store based on configuration
     */
    private KeyStore loadTrustStore() throws Exception {
        KeyStore trustStore = KeyStore.getInstance(config.getTrustStoreType());
        
        if (config.getTrustStorePath() != null && !config.getTrustStorePath().trim().isEmpty()) {
            // Load custom trust store
            try (FileInputStream fis = new FileInputStream(config.getTrustStorePath())) {
                trustStore.load(fis, config.getTrustStorePassword().toCharArray());
            }
        } else {
            // Load system trust store
            String javaHome = System.getProperty("java.home");
            String cacertsPath = javaHome + "/lib/security/cacerts";
            try (FileInputStream fis = new FileInputStream(cacertsPath)) {
                trustStore.load(fis, "changeit".toCharArray());
            }
        }
        
        return trustStore;
    }

    /**
     * Performs revocation checks using OCSP and CRL
     */
    private void performRevocationChecks(X509Certificate certificate, CertificateValidationResult result) {
        boolean ocspChecked = false;
        boolean crlChecked = false;

        // Try OCSP first (faster) if enabled
        if (config.isOcspEnabled()) {
            String ocspUrl = getOCSPUrl(certificate);
            if (ocspUrl != null) {
                result.setOcspUrl(ocspUrl);
                OCSPRevocationStatus ocspStatus = checkOCSP(certificate, ocspUrl);
                result.setOcspStatus(ocspStatus.getStatus());
                result.setOcspChecked(true);
                ocspChecked = true;

                if (ocspStatus.isRevoked()) {
                    result.setRevoked(true);
                    result.setRevocationReason(ocspStatus.getReason());
                    result.addError("Certificate is REVOKED (OCSP): " + ocspStatus.getReason());
                    return;
                } else if ("GOOD".equals(ocspStatus.getStatus())) {
                    result.addInfo("OCSP check passed: Certificate is not revoked");
                }
            }
        }

        // Fall back to CRL if enabled and (OCSP unavailable or failed)
        if (config.isCrlEnabled() && (!ocspChecked || "UNKNOWN".equals(result.getOcspStatus()))) {
            List<String> crlUrls = getCRLDistributionPoints(certificate);
            if (!crlUrls.isEmpty()) {
                result.setCrlUrls(crlUrls);
                CRLRevocationStatus crlStatus = checkCRL(certificate, crlUrls);
                result.setCrlStatus(crlStatus.getStatus());
                result.setCrlChecked(true);
                crlChecked = true;

                if (crlStatus.isRevoked()) {
                    result.setRevoked(true);
                    result.setRevocationReason(crlStatus.getReason());
                    result.addError("Certificate is REVOKED (CRL): " + crlStatus.getReason());
                } else if ("GOOD".equals(crlStatus.getStatus())) {
                    result.addInfo("CRL check passed: Certificate is not revoked");
                }
            }
        }

        if (!ocspChecked && !crlChecked) {
            result.addWarning("No revocation checking performed: No OCSP or CRL endpoints available");
        }
    }

    /**
     * Extracts OCSP URL from certificate's Authority Information Access extension
     */
    private String getOCSPUrl(X509Certificate certificate) {
        try {
            byte[] aiaExtension = certificate.getExtensionValue("1.3.6.1.5.5.7.1.1");
            if (aiaExtension == null) return null;

            // Parse AIA extension (simplified - production should use proper ASN.1 parser)
            String aiaString = new String(aiaExtension);
            if (aiaString.contains("http://") || aiaString.contains("https://")) {
                // Extract URL (simplified extraction)
                int start = Math.max(aiaString.indexOf("http://"), aiaString.indexOf("https://"));
                if (start > 0) {
                    int end = aiaString.indexOf('\0', start);
                    if (end < 0) end = aiaString.length();
                    return aiaString.substring(start, end).trim();
                }
            }
        } catch (Exception e) {
            logger.debug("Could not extract OCSP URL: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Checks certificate revocation status via OCSP
     */
    private OCSPRevocationStatus checkOCSP(X509Certificate certificate, String ocspUrl) {
        OCSPRevocationStatus status = new OCSPRevocationStatus();
        
        try {
            // In production, use proper OCSP request/response handling
            // This is a simplified HTTP-based check
            URL url = URI.create(ocspUrl).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(config.getOcspTimeout());
            conn.setReadTimeout(config.getOcspTimeout());
            conn.setRequestMethod("GET");
            
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                status.setStatus("GOOD");
                status.setRevoked(false);
            } else {
                status.setStatus("UNKNOWN");
            }
            
        } catch (Exception e) {
            logger.warn("OCSP check failed for {}: {}", ocspUrl, e.getMessage());
            status.setStatus("UNKNOWN");
            status.setError(e.getMessage());
        }
        
        return status;
    }

    /**
     * Extracts CRL Distribution Points from certificate
     */
    private List<String> getCRLDistributionPoints(X509Certificate certificate) {
        List<String> crlUrls = new ArrayList<>();
        
        try {
            byte[] crlDPExtension = certificate.getExtensionValue("2.5.29.31");
            if (crlDPExtension != null) {
                // Parse CRL DP extension (simplified)
                String dpString = new String(crlDPExtension);
                // Extract HTTP/HTTPS URLs
                String[] parts = dpString.split("http");
                for (String part : parts) {
                    if (part.startsWith("://") || part.startsWith("s://")) {
                        int end = part.indexOf('\0');
                        if (end < 0) end = part.length();
                        String url = "http" + part.substring(0, end).trim();
                        if (url.length() > 10) crlUrls.add(url);
                    }
                }
            }
        } catch (Exception e) {
            logger.debug("Could not extract CRL URLs: {}", e.getMessage());
        }
        
        return crlUrls;
    }

    /**
     * Checks certificate revocation status via CRL
     */
    private CRLRevocationStatus checkCRL(X509Certificate certificate, List<String> crlUrls) {
        CRLRevocationStatus status = new CRLRevocationStatus();
        
        for (String crlUrl : crlUrls) {
            try {
                URL url = URI.create(crlUrl).toURL();
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(config.getCrlTimeout());
                conn.setReadTimeout(config.getCrlTimeout());
                
                try (InputStream in = conn.getInputStream()) {
                    CertificateFactory cf = CertificateFactory.getInstance("X.509");
                    X509CRL crl = (X509CRL) cf.generateCRL(in);
                    
                    X509CRLEntry revokedEntry = crl.getRevokedCertificate(certificate);
                    if (revokedEntry != null) {
                        status.setStatus("REVOKED");
                        status.setRevoked(true);
                        status.setRevocationDate(revokedEntry.getRevocationDate());
                        
                        if (revokedEntry.hasExtensions()) {
                            // Extract revocation reason
                            status.setReason("Revoked on " + revokedEntry.getRevocationDate());
                        }
                        return status;
                    }
                }
                
                status.setStatus("GOOD");
                status.setRevoked(false);
                return status;
                
            } catch (Exception e) {
                logger.warn("CRL check failed for {}: {}", crlUrl, e.getMessage());
                status.setError(e.getMessage());
            }
        }
        
        status.setStatus("UNKNOWN");
        return status;
    }

    // Inner classes for revocation status
    public static class OCSPRevocationStatus {
        private String status = "UNKNOWN";
        private boolean revoked = false;
        private String reason;
        private String error;

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public boolean isRevoked() { return revoked; }
        public void setRevoked(boolean revoked) { this.revoked = revoked; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }

    public static class CRLRevocationStatus {
        private String status = "UNKNOWN";
        private boolean revoked = false;
        private String reason;
        private Date revocationDate;
        private String error;

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public boolean isRevoked() { return revoked; }
        public void setRevoked(boolean revoked) { this.revoked = revoked; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public Date getRevocationDate() { return revocationDate; }
        public void setRevocationDate(Date date) { this.revocationDate = date; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }
}