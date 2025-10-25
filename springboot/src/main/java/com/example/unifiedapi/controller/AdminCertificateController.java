package com.example.unifiedapi.controller;

import com.example.unifiedapi.service.CertificateManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/certificates")
public class AdminCertificateController {

    private final CertificateManagementService certService;

    @Autowired
    public AdminCertificateController(CertificateManagementService certService) {
        this.certService = certService;
    }

    @GetMapping("/all")
    public ResponseEntity<List<String>> listAllCertificates() {
        try {
            // List all certificates from the base directory (no type filtering)
            List<String> files = certService.listAllCertificates();
            return ResponseEntity.ok(files);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(List.of());
        }
    }

    @GetMapping("/types")
    public ResponseEntity<Map<String, Object>> getSupportedTypes() {
        List<Map<String, String>> types = certService.getSupportedTypes();
        Map<String, Object> response = new HashMap<>();
        response.put("types", types);
        response.put("count", types.size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{type}")
    public ResponseEntity<Map<String, Object>> list(@PathVariable String type) {
        try {
            List<String> files = certService.listCertificates(type);
            Map<String, Object> resp = new HashMap<>();
            resp.put("data", files);
            resp.put("count", files.size());
            resp.put("type", type);
            return ResponseEntity.ok(resp);
        } catch (IOException e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Failed to list certificates: " + e.getMessage());
            errorResp.put("type", type);
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @GetMapping("/{type}/info")
    public ResponseEntity<Map<String, Object>> getTypeInfo(@PathVariable String type) {
        Map<String, Object> info = certService.getCertificateTypeInfo(type);
        return ResponseEntity.ok(info);
    }

    @GetMapping("/{type}/{filename}/details")
    public ResponseEntity<Map<String, Object>> getCertificateDetails(@PathVariable String type, @PathVariable String filename) {
        try {
            Map<String, Object> details = certService.getCertificateInfo(type, filename);
            return ResponseEntity.ok(details);
        } catch (IOException e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Failed to get certificate details: " + e.getMessage());
            errorResp.put("type", type);
            errorResp.put("filename", filename);
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @PostMapping("/{type}/upload")
    public ResponseEntity<Map<String, Object>> upload(@PathVariable String type, @RequestParam("file") MultipartFile file) {
        try {
            String filename = certService.storeCertificate(type, file);
            Map<String, Object> resp = new HashMap<>();
            resp.put("filename", filename);
            resp.put("success", true);
            resp.put("type", type);
            resp.put("size", file.getSize());
            return ResponseEntity.ok(resp);
        } catch (IOException e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Upload failed: " + e.getMessage());
            errorResp.put("type", type);
            errorResp.put("success", false);
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUsersWithCertificates() {
        try {
            List<Map<String, Object>> users = certService.getAllUsersWithCertificates();
            Map<String, Object> response = new HashMap<>();
            response.put("users", users);
            response.put("count", users.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Failed to get users with certificates: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<Map<String, Object>> getUserCertificateInfo(@PathVariable Long userId) {
        try {
            // This would need a method to get user by ID, but for now we'll use the existing method
            List<Map<String, Object>> allUsers = certService.getAllUsersWithCertificates();
            Optional<Map<String, Object>> userOpt = allUsers.stream()
                    .filter(user -> userId.equals(user.get("id")))
                    .findFirst();
            
            if (userOpt.isPresent()) {
                return ResponseEntity.ok(userOpt.get());
            } else {
                Map<String, Object> errorResp = new HashMap<>();
                errorResp.put("error", "User not found");
                errorResp.put("userId", userId);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Failed to get user certificate info: " + e.getMessage());
            errorResp.put("userId", userId);
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @PutMapping("/users/{userId}/certificate-path")
    public ResponseEntity<Map<String, Object>> updateUserCertificatePath(@PathVariable Long userId, @RequestBody Map<String, String> request) {
        try {
            String certificatePath = request.get("certificatePath");
            if (certificatePath == null || certificatePath.trim().isEmpty()) {
                Map<String, Object> errorResp = new HashMap<>();
                errorResp.put("error", "Certificate path is required");
                errorResp.put("userId", userId);
                return ResponseEntity.badRequest().body(errorResp);
            }

            boolean updated = certService.updateUserCertificatePath(userId, certificatePath.trim());
            Map<String, Object> response = new HashMap<>();
            response.put("updated", updated);
            response.put("userId", userId);
            response.put("certificatePath", certificatePath.trim());
            
            if (!updated) {
                response.put("error", "User not found or update failed");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Failed to update certificate path: " + e.getMessage());
            errorResp.put("userId", userId);
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @GetMapping("/users/status")
    public ResponseEntity<Map<String, Object>> getUsersByCertificateStatus() {
        try {
            Map<String, List<Map<String, Object>>> usersByStatus = certService.getUsersByCertificateStatus();
            Map<String, Object> response = new HashMap<>();
            response.put("usersByStatus", usersByStatus);
            response.put("summary", Map.of(
                "withValidCertificates", usersByStatus.get("withValidCertificates").size(),
                "withInvalidCertificates", usersByStatus.get("withInvalidCertificates").size(),
                "withoutCertificates", usersByStatus.get("withoutCertificates").size()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Failed to get users by certificate status: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getCertificateStatistics() {
        try {
            Map<String, Object> statistics = certService.getCertificateStatistics();
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Failed to get certificate statistics: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @DeleteMapping("/{type}/{filename}")
    public ResponseEntity<Map<String, Object>> deleteCertificate(@PathVariable String type, @PathVariable String filename) {
        try {
            boolean deleted = certService.deleteCertificate(type, filename);
            Map<String, Object> response = new HashMap<>();
            response.put("deleted", deleted);
            response.put("filename", filename);
            response.put("type", type);
            
            if (deleted) {
                response.put("success", true);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("error", "Certificate not found or could not be deleted");
                return ResponseEntity.notFound().build();
            }
        } catch (IOException e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Delete failed: " + e.getMessage());
            errorResp.put("type", type);
            errorResp.put("filename", filename);
            errorResp.put("success", false);
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @PutMapping("/{type}/{filename}/rename")
    public ResponseEntity<Map<String, Object>> renameCertificate(
            @PathVariable String type, 
            @PathVariable String filename,
            @RequestBody Map<String, String> request) {
        try {
            String newFilename = request.get("newFilename");
            if (newFilename == null || newFilename.trim().isEmpty()) {
                Map<String, Object> errorResp = new HashMap<>();
                errorResp.put("error", "New filename is required");
                errorResp.put("success", false);
                return ResponseEntity.badRequest().body(errorResp);
            }

            boolean renamed = certService.renameCertificate(type, filename, newFilename.trim());
            Map<String, Object> response = new HashMap<>();
            response.put("renamed", renamed);
            response.put("oldFilename", filename);
            response.put("newFilename", newFilename.trim());
            response.put("type", type);
            
            if (renamed) {
                response.put("success", true);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("error", "Certificate not found or could not be renamed");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (IOException e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Rename failed: " + e.getMessage());
            errorResp.put("oldFilename", filename);
            errorResp.put("success", false);
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @GetMapping("/{type}/{filename}/validate")
    public ResponseEntity<Map<String, Object>> validateCertificateFile(
            @PathVariable String type, 
            @PathVariable String filename) {
        try {
            Map<String, Object> validationResult = certService.validateCertificateFile(type, filename);
            return ResponseEntity.ok(validationResult);
        } catch (IOException e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Validation failed: " + e.getMessage());
            errorResp.put("filename", filename);
            errorResp.put("type", type);
            errorResp.put("success", false);
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @PostMapping("/{type}/{filename}/copy")
    public ResponseEntity<Map<String, Object>> copyCertificate(
            @PathVariable String type, 
            @PathVariable String filename,
            @RequestBody Map<String, String> request) {
        try {
            String newFilename = request.get("newFilename");
            if (newFilename == null || newFilename.trim().isEmpty()) {
                Map<String, Object> errorResp = new HashMap<>();
                errorResp.put("error", "New filename is required");
                errorResp.put("success", false);
                return ResponseEntity.badRequest().body(errorResp);
            }

            String copiedFilename = certService.copyCertificate(type, filename, newFilename.trim());
            Map<String, Object> response = new HashMap<>();
            response.put("copied", true);
            response.put("originalFilename", filename);
            response.put("newFilename", copiedFilename);
            response.put("type", type);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "Copy failed: " + e.getMessage());
            errorResp.put("originalFilename", filename);
            errorResp.put("success", false);
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<String> allCerts = certService.listAllCertificates();
            response.put("status", "healthy");
            response.put("certificateCount", allCerts.size());
            response.put("baseDirectory", "configured");
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "unhealthy");
            response.put("error", e.getMessage());
            response.put("success", false);
            return ResponseEntity.internalServerError().body(response);
        }
    }
}