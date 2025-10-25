package com.example.unifiedapi.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CertificatePathService {

    private static final Logger logger = LoggerFactory.getLogger(CertificatePathService.class);

    @Value("${ance.seal.certificate.default-path:classpath:certificates/icone.crt}")
    private String defaultCertificatePath;

    @Value("${ance.seal.certificate.fallback-path:./certificates/icone.crt}")
    private String fallbackCertificatePath;

    @Value("${ance.seal.certificate.base-dir:/app/resources/certificates}")
    private String baseDirStr;

    private Path baseDir;

    @PostConstruct
    public void init() {
        try {
            // Try to use the configured directory first
            this.baseDir = Paths.get(baseDirStr).toAbsolutePath().normalize();
            
            // If the directory doesn't exist, try to create it
            if (!Files.exists(this.baseDir)) {
                Files.createDirectories(this.baseDir);
            }
            
            logger.info("Certificate base directory initialized: {}", this.baseDir);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create certificates directory: " + baseDirStr, e);
        }
    }

    /**
     * Resolves the certificate path, checking user-provided path first, then defaults
     */
    public String resolveCertificatePath(String userProvidedPath) {
        logger.info("Resolving certificate path. User provided: {}", userProvidedPath);

        if (userProvidedPath != null && !userProvidedPath.trim().isEmpty() &&
                !userProvidedPath.equals("/path/to/certificate.crt")) {
            String resolved = resolveAndValidatePath(userProvidedPath.trim());
            if (resolved != null) {
                logger.info("Using user-provided certificate path: {}", resolved);
                return resolved;
            }
        }

        String resolvedDefault = resolveClasspathResource(defaultCertificatePath);
        if (resolvedDefault != null) return resolvedDefault;

        String autoDetected = autoDetectCertificate();
        if (autoDetected != null) return autoDetected;

        String resolvedFallback = resolveAndValidatePath(fallbackCertificatePath);
        if (resolvedFallback != null) return resolvedFallback;

        throw new IllegalArgumentException("Certificate not found. Please place 'icone.crt' in src/main/resources/certificates/ or provide a valid path.");
    }

    private String resolveClasspathResource(String classpathPath) {
        if (!classpathPath.startsWith("classpath:")) {
            return resolveAndValidatePath(classpathPath);
        }
        try {
            String resourcePath = classpathPath.substring("classpath:".length());
            ClassPathResource resource = new ClassPathResource(resourcePath);
            if (!resource.exists()) return null;
            Path tempFile = Files.createTempFile("cert_", ".crt");
            try (InputStream in = resource.getInputStream()) {
                Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);
            }
            tempFile.toFile().deleteOnExit();
            return tempFile.toAbsolutePath().toString();
        } catch (IOException e) {
            logger.debug("Failed to extract classpath resource: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Returns the certificate chain with the user's certificate path as the first element
     */
    public String[] getAnceCertificateChain(String userCertificatePath) {
        logger.info("Building ANCE certificate chain for user certificate: {}", userCertificatePath);
        
        // Determine the directory of the user certificate to look for intermediate/root certs
        String certificateDir = "";
        if (userCertificatePath != null) {
            Path userCertPath = Paths.get(userCertificatePath);
            if (userCertPath.getParent() != null) {
                certificateDir = userCertPath.getParent().toString();
                logger.debug("Certificate directory determined as: {}", certificateDir);
            }
        }
        
        // Build chain files - look for intermediate/root certs in the same directory as user cert
        String[] chainFiles;
        if (!certificateDir.isEmpty()) {
            chainFiles = new String[]{
                userCertificatePath,
                Paths.get(certificateDir, "TunTrustQualifiedCAInter.crt").toString(),
                Paths.get(certificateDir, "TnTrustQualifiedGovCA.crt").toString()
            };
        } else {
            // Fallback to classpath if we can't determine directory
            logger.warn("Could not determine certificate directory, falling back to classpath");
            chainFiles = new String[]{
                userCertificatePath,
                "classpath:certificates/TunTrustQualifiedCAInter.crt",
                "classpath:certificates/TnTrustQualifiedGovCA.crt"
            };
        }
        
        logger.info("Certificate chain files to process: {}", java.util.Arrays.toString(chainFiles));
        
        List<String> existing = java.util.Arrays.stream(chainFiles)
                .map(path -> {
                    logger.debug("Resolving certificate path: {}", path);
                    String resolved;
                    if (path.startsWith("classpath:")) {
                        resolved = this.resolveClasspathResource(path);
                    } else {
                        resolved = this.resolveAndValidatePath(path);
                    }
                    if (resolved != null) {
                        logger.info("Successfully resolved certificate: {} -> {}", path, resolved);
                    } else {
                        logger.warn("Failed to resolve certificate path: {}", path);
                    }
                    return resolved;
                })
                .filter(s -> s != null)
                .collect(Collectors.toList());
        
        logger.info("Final certificate chain contains {} certificates: {}", existing.size(), existing);
        
        if (existing.isEmpty()) {
            logger.error("No certificates could be resolved for the chain. This may cause signing failures.");
        } else if (existing.size() < chainFiles.length) {
            logger.warn("Some certificates in the chain could not be resolved. Expected: {}, Found: {}", 
                       chainFiles.length, existing.size());
        }
        
        return existing.toArray(new String[0]);
    }

    private String resolveAndValidatePath(String path) {
        if (path == null || path.trim().isEmpty()) return null;
        try {
            String trimmedPath = path.trim();
            // Support file:/ URIs
            if (trimmedPath.startsWith("file:")) {
                String filePath = trimmedPath.substring("file:".length());
                Path fileUriPath = Paths.get(filePath);
                if (Files.exists(fileUriPath) && Files.isReadable(fileUriPath)) {
                    return fileUriPath.toAbsolutePath().toString();
                }
            }
            // Strip leading "resources/" if present
            if (trimmedPath.startsWith("resources/")) {
                trimmedPath = trimmedPath.substring("resources/".length());
            }
            // If it's already an absolute path, use it as is
            Path absolutePath = Paths.get(trimmedPath);
            if (absolutePath.isAbsolute() && Files.exists(absolutePath) && Files.isReadable(absolutePath)) {
                return absolutePath.toString();
            }
            // Try different base directories for relative paths
            String[] basePaths = {
                "src/main/resources/certificates",
                "resources/certificates", 
                "certificates",
                baseDir.toString(),
                "/app/resources/certificates", // Docker container path
                "/app/certificates" // support docker volume/external path
            };
            
            for (String basePath : basePaths) {
                // First try the original path
                Path fullPath = Paths.get(basePath, trimmedPath).toAbsolutePath().normalize();
                if (Files.exists(fullPath) && Files.isReadable(fullPath)) {
                    logger.debug("Found certificate at: {}", fullPath);
                    return fullPath.toString();
                }
                
                // If original path doesn't exist, try alternative extensions
                if (trimmedPath.endsWith(".cer")) {
                    String crtPath = trimmedPath.replace(".cer", ".crt");
                    Path crtFullPath = Paths.get(basePath, crtPath).toAbsolutePath().normalize();
                    if (Files.exists(crtFullPath) && Files.isReadable(crtFullPath)) {
                        logger.debug("Found certificate with .crt extension at: {}", crtFullPath);
                        return crtFullPath.toString();
                    }
                } else if (trimmedPath.endsWith(".crt")) {
                    String cerPath = trimmedPath.replace(".crt", ".cer");
                    Path cerFullPath = Paths.get(basePath, cerPath).toAbsolutePath().normalize();
                    if (Files.exists(cerFullPath) && Files.isReadable(cerFullPath)) {
                        logger.debug("Found certificate with .cer extension at: {}", cerFullPath);
                        return cerFullPath.toString();
                    }
                }
            }
        } catch (Exception e) {
            logger.debug("Invalid certificate path {}: {}", path, e.getMessage());
        }
        return null;
    }

    public String getDefaultCertificatePath() {
        return defaultCertificatePath;
    }

    public String[] getAvailableCertificates() {
        try {
            String[] possible = {"icone.crt", "icone.cer", "icone.pem", "certificate.crt", "certificate.cer", "certificate.pem", "TnTrustQualifiedGovCA.crt", "TunTrustQualifiedCAInter.crt"};
            List<String> found = java.util.Arrays.stream(possible)
                    .filter(name -> new ClassPathResource("certificates/" + name).exists())
                    .collect(Collectors.toList());
            return found.toArray(new String[0]);
        } catch (Exception e) {
            logger.debug("Could not detect certificates: {}", e.getMessage());
        }
        return new String[0];
    }

    private String autoDetectCertificate() {
        String[] exts = {".cer", ".crt", ".pem"};
        String[] bases = {"icone", "certificate", "cert"};
        for (String b : bases) for (String e : exts) {
            String cp = "classpath:certificates/" + b + e;
            String r = resolveClasspathResource(cp);
            if (r != null) return r;
        }
        return null;
    }

    // Disk-backed operations for admin UI
    public List<String> listCertificates(String type) throws IOException {
        // Type parameter kept for backward compatibility but ignored
        return listCertificates();
    }

    public List<String> listCertificates() throws IOException {
        logger.info("Listing certificates from directory: {}", baseDir);
        logger.info("Directory exists: {}", Files.exists(baseDir));
        
        if (!Files.exists(baseDir)) {
            logger.warn("Certificate directory does not exist: {}", baseDir);
            return List.of();
        }
        
        try (var s = Files.list(baseDir)) {
            List<String> files = s.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .collect(Collectors.toList());
            logger.info("Found {} certificate files: {}", files.size(), files);
            return files;
        }
    }

    public List<String> listAllCertificates() throws IOException {
        return listCertificates();
    }

    public String storeCertificate(String type, MultipartFile file) throws IOException {
        // Type parameter kept for backward compatibility but ignored
        if (file.isEmpty()) throw new IOException("Empty file");
        String filename = Paths.get(file.getOriginalFilename()).getFileName().toString();
        Path target = baseDir.resolve(filename).toAbsolutePath().normalize();
        if (!target.startsWith(baseDir.toAbsolutePath())) throw new IOException("Invalid filename");
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return filename;
    }

    public boolean deleteCertificate(String type, String filename) throws IOException {
        // Type parameter kept for backward compatibility but ignored
        Path target = baseDir.resolve(filename).toAbsolutePath().normalize();
        if (!target.startsWith(baseDir.toAbsolutePath())) throw new IOException("Invalid filename");
        return Files.deleteIfExists(target);
    }

    /**
     * Validates if the given path has a valid certificate file extension
     */
    public boolean isValidCertificatePath(String path) {
        if (path == null || path.trim().isEmpty()) {
            return false;
        }
        
        String lowerPath = path.toLowerCase();
        return lowerPath.endsWith(".crt") || 
               lowerPath.endsWith(".cer") || 
               lowerPath.endsWith(".pem") ||
               lowerPath.endsWith(".p12") ||
               lowerPath.endsWith(".pfx");
    }

    /**
     * Rename a certificate file
     */
    public boolean renameCertificate(String type, String oldFilename, String newFilename) throws IOException {
        Path oldPath = baseDir.resolve(oldFilename).toAbsolutePath().normalize();
        Path newPath = baseDir.resolve(newFilename).toAbsolutePath().normalize();
        
        // Security check - ensure paths are within base directory
        if (!oldPath.startsWith(baseDir.toAbsolutePath()) || !newPath.startsWith(baseDir.toAbsolutePath())) {
            throw new IOException("Invalid filename - path traversal not allowed");
        }
        
        // Check if old file exists
        if (!Files.exists(oldPath)) {
            logger.warn("Cannot rename - file does not exist: {}", oldPath);
            return false;
        }
        
        // Check if new file already exists
        if (Files.exists(newPath)) {
            throw new IOException("Cannot rename - target file already exists: " + newFilename);
        }
        
        // Validate new filename extension
        if (!isValidCertificatePath(newFilename)) {
            throw new IOException("Invalid file extension for certificate: " + newFilename);
        }
        
        try {
            Files.move(oldPath, newPath);
            logger.info("Certificate renamed from {} to {}", oldFilename, newFilename);
            return true;
        } catch (IOException e) {
            logger.error("Failed to rename certificate from {} to {}: {}", oldFilename, newFilename, e.getMessage());
            throw e;
        }
    }

    /**
     * Copy a certificate file
     */
    public String copyCertificate(String type, String filename, String newFilename) throws IOException {
        Path sourcePath = baseDir.resolve(filename).toAbsolutePath().normalize();
        Path targetPath = baseDir.resolve(newFilename).toAbsolutePath().normalize();
        
        // Security check - ensure paths are within base directory
        if (!sourcePath.startsWith(baseDir.toAbsolutePath()) || !targetPath.startsWith(baseDir.toAbsolutePath())) {
            throw new IOException("Invalid filename - path traversal not allowed");
        }
        
        // Check if source file exists
        if (!Files.exists(sourcePath)) {
            throw new IOException("Source file does not exist: " + filename);
        }
        
        // Validate new filename extension
        if (!isValidCertificatePath(newFilename)) {
            throw new IOException("Invalid file extension for certificate: " + newFilename);
        }
        
        // If target exists, create a unique name
        String finalFilename = newFilename;
        int counter = 1;
        while (Files.exists(baseDir.resolve(finalFilename))) {
            String nameWithoutExt = newFilename.substring(0, newFilename.lastIndexOf('.'));
            String extension = newFilename.substring(newFilename.lastIndexOf('.'));
            finalFilename = nameWithoutExt + "_" + counter + extension;
            counter++;
        }
        
        Path finalTargetPath = baseDir.resolve(finalFilename);
        
        try {
            Files.copy(sourcePath, finalTargetPath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("Certificate copied from {} to {}", filename, finalFilename);
            return finalFilename;
        } catch (IOException e) {
            logger.error("Failed to copy certificate from {} to {}: {}", filename, finalFilename, e.getMessage());
            throw e;
        }
    }
}