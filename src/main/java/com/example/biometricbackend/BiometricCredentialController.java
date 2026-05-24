package com.example.biometricbackend;

import com.example.biometricbackend.biometric.service.BiometricCredentialService;
import com.example.biometricbackend.biometric.entity.BiometricCredential;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

@RestController
@RequestMapping("/api/credentials")
@CrossOrigin(origins = "*")
public class BiometricCredentialController {

    @Autowired
    private BiometricCredentialService credentialService;

    /**
     * GET /api/credentials/face/{employeeId}
     * Returns the stored FACE descriptor for the employee.
     */
    @GetMapping("/face/{employeeId}")
    public ResponseEntity<?> getFaceDescriptor(@PathVariable String employeeId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<BiometricCredential> creds = credentialService.getCredentialsByEmployee(employeeId);

            Optional<BiometricCredential> faceCred = creds.stream()
                    .filter(c -> c.getCredentialType() == BiometricCredential.CredentialType.FACE && c.isActive())
                    .findFirst();

            if (faceCred.isPresent()) {
                response.put("employeeId", employeeId);
                response.put("credentialType", "FACE");
                response.put("faceDescriptor", faceCred.get().getDescriptor());
                response.put("status", "ACTIVE");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "No active FACE credential found for: " + employeeId);
                return ResponseEntity.status(404).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error fetching face descriptor: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * GET /api/credentials/iris/{employeeId}
     * Returns the stored IRIS descriptor for the employee.
     */
    @GetMapping("/iris/{employeeId}")
    public ResponseEntity<?> getIrisDescriptor(@PathVariable String employeeId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<BiometricCredential> creds = credentialService.getCredentialsByEmployee(employeeId);

            Optional<BiometricCredential> irisCred = creds.stream()
                    .filter(c -> c.getCredentialType() == BiometricCredential.CredentialType.IRIS && c.isActive())
                    .findFirst();

            if (irisCred.isPresent()) {
                response.put("employeeId", employeeId);
                response.put("credentialType", "IRIS");
                response.put("irisDescriptor", irisCred.get().getDescriptor());
                response.put("descriptor",     irisCred.get().getDescriptor()); // alias for compatibility
                response.put("status", "ACTIVE");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "No active IRIS credential found for: " + employeeId);
                return ResponseEntity.status(404).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error fetching iris descriptor: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * GET /api/credentials/{employeeId}/all
     * Returns all credentials for an employee.
     */
    @GetMapping("/{employeeId}/all")
    public ResponseEntity<?> getAllCredentials(@PathVariable String employeeId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<BiometricCredential> creds = credentialService.getCredentialsByEmployee(employeeId);
            response.put("success", true);
            response.put("employeeId", employeeId);
            response.put("credentials", creds);
            response.put("totalCount", creds.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error fetching credentials: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * POST /api/credentials/register
     * Register a new biometric credential.
     *
     * ✅ FIXED: Accepts both field name variants for maximum compatibility:
     *   - "credentialType" OR "biometricType"  → credential type (FACE/IRIS)
     *   - "descriptor"    OR "biometricImage"  → the face/iris descriptor JSON string
     *
     * This handles:
     *   - RegisterBiometric.js  which sends { credentialType, descriptor }
     *   - Old BiometricRegisterPage which may send { biometricType, biometricImage }
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerCredential(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String employeeId = (String) request.get("employeeId");
            String pin        = (String) request.get("pin");

            // ✅ Accept both "credentialType" (RegisterBiometric.js) and "biometricType" (legacy)
            String credentialType = request.get("credentialType") != null
                    ? (String) request.get("credentialType")
                    : (String) request.get("biometricType");

            // ✅ Accept both "descriptor" (RegisterBiometric.js) and "biometricImage" (legacy)
            String descriptor = request.get("descriptor") != null
                    ? (String) request.get("descriptor")
                    : (String) request.get("biometricImage");

            // ── Validate all required fields before calling service ────────
            if (employeeId == null || employeeId.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "employeeId is required");
                return ResponseEntity.status(400).body(response);
            }
            if (credentialType == null || credentialType.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "credentialType is required (FACE or IRIS)");
                return ResponseEntity.status(400).body(response);
            }
            if (descriptor == null || descriptor.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "descriptor/biometricImage is required and cannot be empty");
                return ResponseEntity.status(400).body(response);
            }
            if (pin == null || pin.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "pin is required");
                return ResponseEntity.status(400).body(response);
            }

            // ── Parse credential type enum ─────────────────────────────────
            BiometricCredential.CredentialType type;
            try {
                type = BiometricCredential.CredentialType.valueOf(credentialType.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                response.put("success", false);
                response.put("message", "Invalid credentialType: '" + credentialType + "'. Must be FACE or IRIS.");
                return ResponseEntity.status(400).body(response);
            }

            // ── Call service ───────────────────────────────────────────────
            response = credentialService.registerCredential(
                    employeeId.trim(),
                    pin.trim(),
                    type,
                    descriptor.trim()
            );
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            // ✅ Return full error message so frontend can display it clearly
            response.put("success", false);
            response.put("message", "Registration failed: " + e.getMessage());
            response.put("errorType", e.getClass().getSimpleName());
            return ResponseEntity.status(400).body(response);
        }
    }

    /**
     * POST /api/credentials/verify-face
     * Verify face biometric + PIN.
     */
    @PostMapping("/verify-face")
    public ResponseEntity<?> verifyFace(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String employeeId = (String) request.get("employeeId");
            String pin        = (String) request.get("pin");
            String descriptor = (String) request.get("descriptor");

            response = credentialService.verifyFace(employeeId, pin, descriptor);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Face verification failed: " + e.getMessage());
            return ResponseEntity.status(401).body(response);
        }
    }

    /**
     * POST /api/credentials/verify-iris
     * Verify iris biometric + PIN.
     */
    @PostMapping("/verify-iris")
    public ResponseEntity<?> verifyIris(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String employeeId = (String) request.get("employeeId");
            String pin        = (String) request.get("pin");
            String descriptor = (String) request.get("descriptor");

            response = credentialService.verifyIris(employeeId, pin, descriptor);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Iris verification failed: " + e.getMessage());
            return ResponseEntity.status(401).body(response);
        }
    }
}