package com.example.unifiedapi.service;
import com.example.unifiedapi.dto.FileData;
import com.example.unifiedapi.dto.TtnConsultEfactRequest;
import com.example.unifiedapi.dto.TtnConsultEfactResponse;
import com.example.unifiedapi.dto.WorkflowResponse;
import com.example.unifiedapi.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.DocumentBuilder;
import org.w3c.dom.Document;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathFactory;
import javax.xml.xpath.XPathConstants;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handles processing of individual invoice files through the complete workflow.
 * Designed for parallel execution - each instance processes one file independently.
 */
@Service
public class InvoiceFileProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(InvoiceFileProcessor.class);
    
    private final XmlSignatureService xmlSignatureService;
    private final TtnIntegrationService ttnIntegrationService;
    private final TtnTransformationService ttnTransformationService;
    private final ProgressTrackingService progressTrackingService;
    private final UserCredentialsService userCredentialsService;
    private final OperationLogService operationLogService;
    private final TtnOperationsService ttnOperationsService;
    private final SignatureValidationService signatureValidationService;
    
    @Autowired
    public InvoiceFileProcessor(XmlSignatureService xmlSignatureService,
                                TtnIntegrationService ttnIntegrationService,
                                TtnTransformationService ttnTransformationService,
                                ProgressTrackingService progressTrackingService,
                                UserCredentialsService userCredentialsService,
                                OperationLogService operationLogService,
                                TtnOperationsService ttnOperationsService,
                                SignatureValidationService signatureValidationService) {
        this.xmlSignatureService = xmlSignatureService;
        this.ttnIntegrationService = ttnIntegrationService;
        this.ttnTransformationService = ttnTransformationService;
        this.progressTrackingService = progressTrackingService;
        this.userCredentialsService = userCredentialsService;
        this.operationLogService = operationLogService;
        this.ttnOperationsService = ttnOperationsService;
        this.signatureValidationService = signatureValidationService;
    }
    
    /**
     * Process a single invoice file through the complete workflow (thread-safe for parallel processing)
     */
    public WorkflowResponse.FileProcessingResult processInvoiceFile(
            FileData fileData, User currentUser, String sessionId,
            Map<String, String> signedXmlFiles, Map<String, String> validationReports,
            Map<String, String> htmlFiles, Map<String, String> errorReports,
            AtomicInteger successfulFiles, AtomicInteger failedFiles) {
        
    String filename = fileData.getFilename();
    WorkflowResponse.FileProcessingResult fileResult = new WorkflowResponse.FileProcessingResult(filename);

    // Declare base64XmlContent at the top so it is visible throughout the method
    String base64XmlContent = null;

    logger.info("🔄 Processing invoice file: {} (parallel)", filename);

    // Update file progress to processing
    progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "VALIDATE_CERT", 5, null);

    try {
            // Step 0: Validate user certificate before signing
            logger.info("Step 0: Validating user certificate for file: {} (parallel)", filename);
            progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "VALIDATE_CERT", 10, null);
            
            SignatureValidationService.SignatureValidationResult certValidation = 
                signatureValidationService.validateUserCertificateForSigning(currentUser);
            
            if (!certValidation.isValid()) {
                String errorMsg = "Certificate validation failed: " + 
                    (certValidation.getErrors().isEmpty() ? certValidation.getStatus() : 
                     String.join(", ", certValidation.getErrors()));
                logger.warn("Certificate validation failed for file: {} (parallel): {}", filename, errorMsg);
                fileResult.setErrorMessage(errorMsg);
                fileResult.setStage("CERT_VALIDATION_FAILED");
                progressTrackingService.updateFileProgress(sessionId, filename, "FAILED", "FAILED", 100, 
                    "Échec de validation du certificat: " + errorMsg);
                fileResult.setSuccess(false);
                failedFiles.incrementAndGet();
                // Store error report
                errorReports.put(filename, generateErrorReport(filename, new Exception(errorMsg)));
                // Log operation details for failed files
                logProcessingFailure(fileData, currentUser, new Exception(errorMsg));
                return fileResult;
            }
            
            // Log certificate validation warnings if any
            if (!certValidation.getWarnings().isEmpty()) {
                logger.warn("Certificate validation warnings for file: {} (parallel): {}", 
                    filename, String.join(", ", certValidation.getWarnings()));
            }
            
            logger.info("✅ Certificate validation completed for file: {} (parallel)", filename);
            progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "SIGN", 15, 
                "Certificat validé avec succès");
            
            // Step 1: Sign XML
            logger.info("Step 1: Signing XML file: {} (parallel)", filename);
            progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "SIGN", 20, null);
            
            // Create temporary MultipartFile from FileData
            MultipartFile tempFile = createTempMultipartFile(fileData);
            
            String signedXml = xmlSignatureService.signXmlWithCredentials(
                tempFile, userCredentialsService.getCertificatePath(currentUser), 
                userCredentialsService.getAnceSealPin(currentUser), sessionId, filename, currentUser
            );
            fileResult.getStages().setSignCompleted(true);
            fileResult.setStage("SIGN_COMPLETED");
            logger.info("Signed XML content: {}", signedXml);

            // Save signed XML file to temp/downloads directory
            try {
                saveSignedXmlToFile(signedXml, filename, sessionId);
                logger.info("✅ Signed XML file saved to temp/downloads for file: {} (parallel)", filename);
            } catch (IOException e) {
                logger.warn("⚠️ Failed to save signed XML file to temp/downloads for file: {} (parallel): {}", filename, e.getMessage());
                // Continue processing even if file save fails
            }

            // Move to SAVE stage after signing is completed
            progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "SAVE", 5, null);
            logger.info("✅ Signature completed for file: {} (parallel)", filename);
             // Step 2: Validate signed XML
            logger.info("Step 2: Validating signed XML for file: {} (parallel)", filename);
            progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "VALIDATE", 10, null);
            
            String validationReport = null;
            try {
                // Validate signed XML using SignatureValidationService
                SignatureValidationService.XMLValidationResult xmlValidation = 
                    signatureValidationService.validateSignedXmlDocument(signedXml.getBytes(), filename);
                
                if (xmlValidation.isValid()) {
                    validationReport = String.format("XML signature validation completed successfully for %s. " +
                        "Found %d signature(s). Status: %s", 
                        filename, xmlValidation.getSignatureCount(), xmlValidation.getStatus());
                    
                    // Add info messages if any
                    if (!xmlValidation.getInfo().isEmpty()) {
                        validationReport += ". Info: " + String.join(", ", xmlValidation.getInfo());
                    }
                    
                    // Log warnings if any
                    if (!xmlValidation.getWarnings().isEmpty()) {
                        logger.warn("XML signature validation warnings for file: {} (parallel): {}", 
                            filename, String.join(", ", xmlValidation.getWarnings()));
                        validationReport += ". Warnings: " + String.join(", ", xmlValidation.getWarnings());
                    }
                    
                    fileResult.getStages().setValidateCompleted(true);
                    fileResult.setStage("VALIDATE_COMPLETED");
                    progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "VALIDATE", 100, 
                        "Validation XML signature terminée");
                    logger.info("✅ XML signature validation completed for file: {} (parallel)", filename);
                    
                } else {
                    // Validation failed
                    String errorMsg = "XML signature validation failed: " + 
                        (xmlValidation.getErrors().isEmpty() ? xmlValidation.getStatus() : 
                         String.join(", ", xmlValidation.getErrors()));
                    
                    validationReport = errorMsg;
                    fileResult.setErrorMessage(errorMsg);
                    fileResult.setStage("VALIDATE_FAILED");
                    progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "VALIDATE", 70, 
                        "Échec de validation XML signature: " + xmlValidation.getStatus());
                    logger.warn("XML signature validation failed for file: {} (parallel): {}", filename, errorMsg);
                }
                
            } catch (Exception validationError) {
                logger.warn("XML signature validation failed for file: {} (parallel) - continuing: {}", filename, validationError.getMessage());
                validationReport = "Validation failed: " + validationError.getMessage();
                fileResult.setErrorMessage("XML signature validation failed: " + validationError.getMessage());
                fileResult.setStage("VALIDATE_FAILED");
                progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "VALIDATE", 70, 
                    "Échec de validation XML signature: " + validationError.getMessage());
            }
            
            // Step 3: Save to TTN
            logger.info("Step 3: Saving to TTN e-facturation system - file: {} (parallel)", filename);
            progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "SAVE", 30, null);
            
            String ttnInvoiceId = null;
            try {
                ttnInvoiceId = ttnIntegrationService.saveSingleFileToTtn(signedXml, filename, currentUser);
                // Check for SOAP Fault in TTN response (not a valid TTN ID)
                if (ttnInvoiceId != null && ttnInvoiceId.contains("<S:Fault")) {
                    String faultMessage = extractFaultMessage(ttnInvoiceId);
                    String errorMsg = faultMessage != null ? faultMessage : "TTN a retourné une erreur";
                    logger.warn("TTN save SOAP Fault for file: {}: {}", filename, errorMsg);
                    fileResult.setErrorMessage(errorMsg);
                    fileResult.setStage("SAVE_FAILED");
                    progressTrackingService.updateFileProgress(sessionId, filename, "FAILED", "FAILED", 100, 
                         errorMsg);
                    fileResult.setSuccess(false);
                    failedFiles.incrementAndGet();
                    // Store error report
                    errorReports.put(filename, generateErrorReport(filename, new Exception(errorMsg)));
                    // Log operation details for failed files
                    logProcessingFailure(fileData, currentUser, new Exception(errorMsg));
                    return fileResult;
                } else {
                    // Successfully saved to TTN
                    fileResult.setTtnInvoiceId(ttnInvoiceId);
                    fileResult.getStages().setSaveCompleted(true);
                    fileResult.setStage("SAVE_COMPLETED");
                    // Update progress tracking with TTN invoice ID
                    progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "SAVE", 50,
                        "Facture sauvegardée avec ID TTN: " + ttnInvoiceId);
                    // Set the TTN Invoice ID in progress tracking
                    progressTrackingService.setTtnInvoiceId(sessionId, filename, ttnInvoiceId);
                    logger.info("✅ TTN save completed for file: {} with ID: {} (parallel)", filename, ttnInvoiceId);
                }
            } catch (Exception saveError) {
                logger.warn("TTN save failed for file: {} (parallel) - continuing with validation: {}", filename, saveError.getMessage());
                fileResult.setErrorMessage("TTN save failed: " + saveError.getMessage());
                fileResult.setStage("SAVE_FAILED");
                progressTrackingService.updateFileProgress(sessionId, filename, "FAILED", "FAILED", 100, 
                    "Échec de sauvegarde TTN: " + saveError.getMessage());
                fileResult.setSuccess(false);
                failedFiles.incrementAndGet();
                // Store error report
                errorReports.put(filename, generateErrorReport(filename, saveError));
                // Log operation details for failed files
                logProcessingFailure(fileData, currentUser, saveError);
                return fileResult;
            }

           
            
             // Step 4: Transform to HTML
            logger.info("Step 4: Transforming to HTML for file: {} (parallel)", filename);
            progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "TRANSFORM", 10, null);
            
            String htmlContent = null;
            try {
                // Get user credentials from passed user
                String ttnUsername = userCredentialsService.getTtnUsername(currentUser);
                String ttnPassword = userCredentialsService.getTtnPassword(currentUser);
                String ttnMatriculeFiscal = userCredentialsService.getTtnMatriculeFiscal(currentUser);

                TtnConsultEfactRequest fullRequest = new TtnConsultEfactRequest(ttnUsername, ttnPassword, ttnMatriculeFiscal, ttnInvoiceId);

                int maxTries = 5;
                int tries = 0;
                while (tries < maxTries) {
                    TtnConsultEfactResponse response = ttnOperationsService.consultEfact(fullRequest);
                    String rawResponse = response.getRawResponse();
                    // Extract <xmlContent> (base64) from SOAP response
                    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                    factory.setNamespaceAware(true);
                    DocumentBuilder builder = factory.newDocumentBuilder();
                    Document doc = builder.parse(new ByteArrayInputStream(rawResponse.getBytes()));
                    XPath xpath = XPathFactory.newInstance().newXPath();
                    String expression = "//*[local-name()='xmlContent']";
                    base64XmlContent = (String) xpath.evaluate(expression, doc, XPathConstants.STRING);
                    if (base64XmlContent != null && !base64XmlContent.trim().isEmpty()) {
                        break;
                    }
                    tries++;
                    if (tries < maxTries) {
                        logger.info("xmlContent not available yet for file: {} (try {}/{}) - waiting 5s", filename, tries, maxTries);
                        Thread.sleep(5000);
                    }
                }

                if (base64XmlContent == null || base64XmlContent.trim().isEmpty()) {
                    throw new RuntimeException("xmlContent not available after " + maxTries + " tries");
                }

                htmlContent = ttnTransformationService.transformXmlToHtml(
                    base64XmlContent, ttnUsername, ttnPassword, ttnMatriculeFiscal, filename
                );
                fileResult.getStages().setTransformCompleted(true);
                fileResult.setStage("TRANSFORM_COMPLETED");
                progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "TRANSFORM", 90, 
                    "Transformation HTML terminée");
                logger.info("✅ HTML transformation completed for file: {} (parallel)", filename);
            } catch (Exception transformError) {
                logger.warn("HTML transformation failed for file: {} (parallel): {}", filename, transformError.getMessage());
                htmlContent = "Transformation failed: " + transformError.getMessage();
                fileResult.setErrorMessage("HTML transformation failed: " + transformError.getMessage());
                fileResult.setStage("TRANSFORM_FAILED");
                progressTrackingService.updateFileProgress(sessionId, filename, "PROCESSING", "TRANSFORM", 90, 
                    "Échec de transformation HTML: " + transformError.getMessage());
            }
            
            // Store results in thread-safe collections
            // Save the TTN-validated signed XML (decoded from base64) for the user
            if (base64XmlContent != null && !base64XmlContent.trim().isEmpty()) {
                try {
                    byte[] decodedBytes = java.util.Base64.getDecoder().decode(base64XmlContent);
                    String decodedXml = new String(decodedBytes, java.nio.charset.StandardCharsets.UTF_8);
                    signedXmlFiles.put(filename, decodedXml);
                } catch (Exception decodeEx) {
                    logger.warn("Failed to decode base64XmlContent for file: {}: {}", filename, decodeEx.getMessage());
                    signedXmlFiles.put(filename, base64XmlContent); // fallback: save as base64
                }
            } else {
                signedXmlFiles.put(filename, signedXml);
            }
            if (validationReport != null) {
                validationReports.put(filename, validationReport);
            }
            if (htmlContent != null) {
                htmlFiles.put(filename, htmlContent);
            }
            
            // Mark file as completed with TTN ID in message
            String completionMessage = ttnInvoiceId != null ?
                "Traitement terminé avec succès - TTN ID: " + ttnInvoiceId :
                "Traitement terminé avec succès";
            progressTrackingService.updateFileProgress(sessionId, filename, "COMPLETED", "COMPLETED", 100,
                completionMessage);
            
            fileResult.setSuccess(true);
            fileResult.setStage("COMPLETED");
            successfulFiles.incrementAndGet();
            logger.info("✅ File processing completed successfully: {} (parallel)", filename);
            
            // Log successful operation
            logProcessingSuccess(fileData, currentUser, ttnInvoiceId);
            
        } catch (Exception e) {
            logger.error("❌ Failed to process file: {} (parallel) - {}", filename, e.getMessage(), e);
            fileResult.setSuccess(false);
            fileResult.setErrorMessage("Processing failed: " + e.getMessage());
            fileResult.setStage("FAILED");
            
            // Store error report
            errorReports.put(filename, generateErrorReport(filename, e));
            
            // Update progress to failed
            progressTrackingService.updateFileProgress(sessionId, filename, "FAILED", "FAILED", 100, 
                "Échec: " + e.getMessage());
            
            failedFiles.incrementAndGet();
            
            // Log operation details for failed files
            logProcessingFailure(fileData, currentUser, e);
        }
        
        return fileResult;
    }
    
    /**
     * Create temporary MultipartFile from FileData
     */
    private MultipartFile createTempMultipartFile(FileData fileData) {
        return new MultipartFile() {
            @Override
            public String getName() { return "file"; }

            @Override
            public String getOriginalFilename() { return fileData.getFilename(); }

            @Override
            public String getContentType() { return fileData.getContentType(); }

            @Override
            public boolean isEmpty() { return fileData.getContent().length == 0; }

            @Override
            public long getSize() { return fileData.getSize(); }

            @Override
            public byte[] getBytes() { return fileData.getContent(); }

            @Override
            public InputStream getInputStream() { return new ByteArrayInputStream(fileData.getContent()); }

            @Override
            public void transferTo(File dest) throws IOException, IllegalStateException {
                try (FileOutputStream fos = new FileOutputStream(dest)) {
                    fos.write(fileData.getContent());
                }
            }
        };
    }

    /**
     * Generate error report for failed file processing
     */
    private String generateErrorReport(String filename, Exception e) {
        StringBuilder report = new StringBuilder();
        report.append("=== ERROR REPORT ===\n");
        report.append("File: ").append(filename).append("\n");
        report.append("Error: ").append(e.getMessage()).append("\n");
        report.append("Type: ").append(e.getClass().getSimpleName()).append("\n");
        report.append("Timestamp: ").append(new java.util.Date()).append("\n\n");

        if (e.getCause() != null) {
            report.append("Root cause: ").append(e.getCause().getMessage()).append("\n");
        }

        return report.toString();
    }

    /**
     * Log processing success details
     */
    private void logProcessingSuccess(FileData fileData, User currentUser, String ttnInvoiceId) {
        try {
            String details = ttnInvoiceId != null ? 
                "Workflow processing completed successfully - TTN ID: " + ttnInvoiceId :
                "Workflow processing completed successfully";

            operationLogService.logOperationWithUser(
                currentUser, "WORKFLOW_PROCESS", "SUCCESS", fileData.getSize(), fileData.getFilename(),
                details, null
            );
        } catch (Exception logError) {
            logger.warn("Failed to log operation details: {}", logError.getMessage());
        }
    }

    /**
     * Log processing failure details
     */
    private void logProcessingFailure(FileData fileData, User currentUser, Exception e) {
        try {
            operationLogService.logOperationWithUser(
                currentUser, "WORKFLOW_PROCESS", "FAILURE", fileData.getSize(), fileData.getFilename(),
                "Workflow processing failed: " + e.getMessage(), e.getMessage()
            );
        } catch (Exception logError) {
            logger.warn("Failed to log operation details: {}", logError.getMessage());
        }
    }

    /**
     * Extracts the <faultMessage> content from a TTN SOAP Fault XML string.
     */
      private String extractFaultMessage(String soapFaultXml) {
        if (soapFaultXml == null) return null;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(soapFaultXml.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            XPath xpath = XPathFactory.newInstance().newXPath();
            String expression = "//*[local-name()='faultMessage']";
            String faultMessage = (String) xpath.evaluate(expression, doc, XPathConstants.STRING);
            return (faultMessage != null && !faultMessage.trim().isEmpty()) ? faultMessage.trim() : null;
        } catch (Exception e) {
            logger.warn("Failed to extract <faultMessage> from TTN SOAP Fault: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Saves the signed XML content to a file in the temp/downloads directory
     */
    private void saveSignedXmlToFile(String signedXml, String originalFilename, String sessionId) throws IOException {
        // Create the temp/downloads directory if it doesn't exist
        File downloadsDir = new File("temp/downloads");
        if (!downloadsDir.exists()) {
            boolean created = downloadsDir.mkdirs();
            if (created) {
                logger.info("Created temp/downloads directory");
            }
        }

        // Generate a unique filename with session ID and timestamp
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String baseFilename = originalFilename.replaceAll("\\.[^.]*$", ""); // Remove extension
        String signedFilename = String.format("%s_signed_%s_%s.xml", baseFilename, sessionId.substring(0, 8), timestamp);
        
        File signedFile = new File(downloadsDir, signedFilename);
        
        // Write the signed XML content to the file
        try (FileOutputStream fos = new FileOutputStream(signedFile)) {
            fos.write(signedXml.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            fos.flush();
        }
        
        logger.info("Signed XML file saved: {}", signedFile.getAbsolutePath());
    }
}
