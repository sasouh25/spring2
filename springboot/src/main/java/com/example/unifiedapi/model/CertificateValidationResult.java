package com.example.unifiedapi.model;

import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Result of certificate validation including detailed information and status
 */
public class CertificateValidationResult {
    
    private String certificatePath;
    private X509Certificate certificate;
    private Date validationTimestamp;
    private boolean valid = false;
    private boolean expired = false;
    private boolean revoked = false;
    private boolean chainValid = false;
    private String status = "UNKNOWN";
    
    // Certificate details
    private String subject;
    private String issuer;
    private String serialNumber;
    private Date notBefore;
    private Date notAfter;
    
    // Chain information
    private int chainLength = 0;
    private List<String> chainDetails = new ArrayList<>();
    private String trustedRoot;
    
    // Key usage
    private List<String> keyUsage = new ArrayList<>();
    
    // Revocation checking
    private boolean ocspChecked = false;
    private String ocspStatus;
    private String ocspUrl;
    private boolean crlChecked = false;
    private String crlStatus;
    private List<String> crlUrls = new ArrayList<>();
    private String revocationReason;
    
    // Messages
    private List<String> errors = new ArrayList<>();
    private List<String> warnings = new ArrayList<>();
    private List<String> info = new ArrayList<>();
    
    // Constructors
    public CertificateValidationResult() {}
    
    public CertificateValidationResult(String certificatePath) {
        this.certificatePath = certificatePath;
        this.validationTimestamp = new Date();
    }
    
    // Helper methods
    public void addError(String error) {
        this.errors.add(error);
    }
    
    public void addWarning(String warning) {
        this.warnings.add(warning);
    }
    
    public void addInfo(String info) {
        this.info.add(info);
    }
    
    // Getters and Setters
    public String getCertificatePath() {
        return certificatePath;
    }
    
    public void setCertificatePath(String certificatePath) {
        this.certificatePath = certificatePath;
    }
    
    public X509Certificate getCertificate() {
        return certificate;
    }
    
    public void setCertificate(X509Certificate certificate) {
        this.certificate = certificate;
    }
    
    public Date getValidationTimestamp() {
        return validationTimestamp;
    }
    
    public void setValidationTimestamp(Date validationTimestamp) {
        this.validationTimestamp = validationTimestamp;
    }
    
    public boolean isValid() {
        return valid;
    }
    
    public void setValid(boolean valid) {
        this.valid = valid;
    }
    
    public boolean isExpired() {
        return expired;
    }
    
    public void setExpired(boolean expired) {
        this.expired = expired;
    }
    
    public boolean isRevoked() {
        return revoked;
    }
    
    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }
    
    public boolean isChainValid() {
        return chainValid;
    }
    
    public void setChainValid(boolean chainValid) {
        this.chainValid = chainValid;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getIssuer() {
        return issuer;
    }
    
    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }
    
    public String getSerialNumber() {
        return serialNumber;
    }
    
    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }
    
    public Date getNotBefore() {
        return notBefore;
    }
    
    public void setNotBefore(Date notBefore) {
        this.notBefore = notBefore;
    }
    
    public Date getNotAfter() {
        return notAfter;
    }
    
    public void setNotAfter(Date notAfter) {
        this.notAfter = notAfter;
    }
    
    public int getChainLength() {
        return chainLength;
    }
    
    public void setChainLength(int chainLength) {
        this.chainLength = chainLength;
    }
    
    public List<String> getChainDetails() {
        return chainDetails;
    }
    
    public void setChainDetails(List<String> chainDetails) {
        this.chainDetails = chainDetails;
    }
    
    public String getTrustedRoot() {
        return trustedRoot;
    }
    
    public void setTrustedRoot(String trustedRoot) {
        this.trustedRoot = trustedRoot;
    }
    
    public List<String> getKeyUsage() {
        return keyUsage;
    }
    
    public void setKeyUsage(List<String> keyUsage) {
        this.keyUsage = keyUsage;
    }
    
    public boolean isOcspChecked() {
        return ocspChecked;
    }
    
    public void setOcspChecked(boolean ocspChecked) {
        this.ocspChecked = ocspChecked;
    }
    
    public String getOcspStatus() {
        return ocspStatus;
    }
    
    public void setOcspStatus(String ocspStatus) {
        this.ocspStatus = ocspStatus;
    }
    
    public String getOcspUrl() {
        return ocspUrl;
    }
    
    public void setOcspUrl(String ocspUrl) {
        this.ocspUrl = ocspUrl;
    }
    
    public boolean isCrlChecked() {
        return crlChecked;
    }
    
    public void setCrlChecked(boolean crlChecked) {
        this.crlChecked = crlChecked;
    }
    
    public String getCrlStatus() {
        return crlStatus;
    }
    
    public void setCrlStatus(String crlStatus) {
        this.crlStatus = crlStatus;
    }
    
    public List<String> getCrlUrls() {
        return crlUrls;
    }
    
    public void setCrlUrls(List<String> crlUrls) {
        this.crlUrls = crlUrls;
    }
    
    public String getRevocationReason() {
        return revocationReason;
    }
    
    public void setRevocationReason(String revocationReason) {
        this.revocationReason = revocationReason;
    }
    
    public List<String> getErrors() {
        return errors;
    }
    
    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
    
    public List<String> getWarnings() {
        return warnings;
    }
    
    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }
    
    public List<String> getInfo() {
        return info;
    }
    
    public void setInfo(List<String> info) {
        this.info = info;
    }
}
