package com.example.biometricbackend.biometric.service;

import com.example.biometricbackend.biometric.entity.BiometricCredential;
import com.example.biometricbackend.biometric.exception.CredentialNotFoundException;
import com.example.biometricbackend.biometric.exception.EmployeeNotFoundException;
import com.example.biometricbackend.biometric.repository.BiometricCredentialRepository;
import com.example.biometricbackend.biometric.repository.EmployeeRepository;
import com.example.biometricbackend.biometric.util.PinHashUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class BiometricCredentialServiceImpl implements BiometricCredentialService {

    @Autowired
    private BiometricCredentialRepository credentialRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    private static final double FACE_THRESHOLD = 0.45;
    private static final double IRIS_THRESHOLD = 0.40;

    @Override
    public Map<String, Object> registerCredential(String employeeId, String pin,
                                                   BiometricCredential.CredentialType type, String descriptor) {
        Map<String, Object> response = new HashMap<>();

        // Validate employee exists
        if (!employeeRepository.existsByEmployeeId(employeeId)) {
            throw new EmployeeNotFoundException("Employee not found: " + employeeId);
        }

        // Hash the PIN
        String pinHash = PinHashUtil.hash(pin);

        // Check if credential already exists, if so update
        Optional<BiometricCredential> existing = credentialRepository
                .findByEmployeeIdAndCredentialType(employeeId, type);

        BiometricCredential credential;
        if (existing.isPresent()) {
            credential = existing.get();
        } else {
            credential = new BiometricCredential();
            credential.setEmployeeId(employeeId);
            credential.setCredentialType(type);
        }

        credential.setPinHash(pinHash);
        credential.setDescriptor(descriptor);
        credential.setActive(true);
        credentialRepository.save(credential);

        response.put("success", true);
        response.put("message", type.name() + " biometric registered successfully for " + employeeId);
        response.put("credentialId", credential.getId());
        return response;
    }

    @Override
    public Map<String, Object> verifyFace(String employeeId, String pin, String descriptor) {
        return verifyBiometric(employeeId, pin, descriptor,
                BiometricCredential.CredentialType.FACE, FACE_THRESHOLD);
    }

    @Override
    public Map<String, Object> verifyIris(String employeeId, String pin, String descriptor) {
        return verifyBiometric(employeeId, pin, descriptor,
                BiometricCredential.CredentialType.IRIS, IRIS_THRESHOLD);
    }

    @Override
    public Map<String, Object> verifyPin(String employeeId, String pin) {
        Map<String, Object> response = new HashMap<>();

        BiometricCredential credential = credentialRepository
                .findByEmployeeIdAndCredentialType(employeeId, BiometricCredential.CredentialType.FACE)
                .or(() -> credentialRepository
                        .findByEmployeeIdAndCredentialType(employeeId, BiometricCredential.CredentialType.IRIS))
                .orElseThrow(() -> new CredentialNotFoundException("No credentials found for: " + employeeId));

        if (!PinHashUtil.verify(pin, credential.getPinHash())) {
            response.put("success", false);
            response.put("message", "Invalid PIN");
            return response;
        }

        response.put("success", true);
        response.put("message", "PIN verified");
        response.put("employeeId", employeeId);
        return response;
    }

    @Override
    public List<BiometricCredential> getCredentialsByEmployee(String employeeId) {
        return credentialRepository.findByEmployeeId(employeeId);
    }

    // ═══════════════════════════════════════════════════════════════
    // NEW METHOD: getCredentialsByDevice
    //
    // PURPOSE:
    //   Called by GET /api/biometric/device/credentials?deviceName=...
    //   LoginBiometric.js (frontend) uses this to fetch ALL active
    //   credentials, then filters client-side by employeeId + type.
    //
    // WHY ALL CREDENTIALS:
    //   The BiometricCredential entity has no deviceName column.
    //   Rather than a schema change, we return all ACTIVE credentials.
    //   The frontend already does the match:
    //     credentials.find(c => c.employeeId === id && c.biometricType === type && c.status === "ACTIVE")
    //
    // RESPONSE SHAPE (matches what LoginBiometric.js expects):
    //   {
    //     "deviceName": "Laptop Camera",
    //     "credentials": [
    //       {
    //         "credentialId": 1,
    //         "employeeId": "ABS014",
    //         "biometricType": "FACE",
    //         "status": "ACTIVE"
    //       }, ...
    //     ]
    //   }
    // ═══════════════════════════════════════════════════════════════
    @Override
    public Map<String, Object> getCredentialsByDevice(String deviceName) {
        Map<String, Object> response = new HashMap<>();

        // Fetch all active credentials from DB
        List<BiometricCredential> activeCredentials = credentialRepository
                .findAll()
                .stream()
                .filter(BiometricCredential::isActive)
                .collect(Collectors.toList());

        // Map to the shape LoginBiometric.js expects
        List<Map<String, Object>> credList = activeCredentials.stream()
                .map(c -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("credentialId",  c.getId());
                    item.put("employeeId",    c.getEmployeeId());
                    item.put("biometricType", c.getCredentialType().name());  // "FACE" / "IRIS"
                    item.put("status",        c.isActive() ? "ACTIVE" : "INACTIVE");
                    return item;
                })
                .collect(Collectors.toList());

        response.put("deviceName",   deviceName != null ? deviceName : "Unknown");
        response.put("credentials",  credList);
        response.put("totalCount",   credList.size());

        return response;
    }

    // ─────────────────────────────────────────────────────────────
    // PRIVATE HELPERS
    // ─────────────────────────────────────────────────────────────

    private Map<String, Object> verifyBiometric(String employeeId, String pin, String inputDescriptor,
                                                  BiometricCredential.CredentialType type, double threshold) {
        Map<String, Object> response = new HashMap<>();

        BiometricCredential credential = credentialRepository
                .findByEmployeeIdAndCredentialType(employeeId, type)
                .orElseThrow(() -> new CredentialNotFoundException(
                        "No " + type.name() + " credential found for: " + employeeId));

        if (!credential.isActive()) {
            response.put("success", false);
            response.put("message", "Credential is inactive");
            return response;
        }

        // Verify PIN first
        if (!PinHashUtil.verify(pin, credential.getPinHash())) {
            response.put("success", false);
            response.put("message", "Invalid PIN");
            return response;
        }

        // Compare descriptors
        try {
            double distance = euclideanDistance(inputDescriptor, credential.getDescriptor());
            boolean matched = distance < threshold;

            response.put("success", matched);
            response.put("distance", distance);
            response.put("message", matched ? "Authentication successful" : "Biometric mismatch");
            if (matched) {
                response.put("employeeId", employeeId);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Descriptor comparison failed: " + e.getMessage());
        }

        return response;
    }

    private double euclideanDistance(String desc1Json, String desc2Json) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        double[] d1 = mapper.readValue(desc1Json, double[].class);
        double[] d2 = mapper.readValue(desc2Json, double[].class);

        double sum = 0;
        for (int i = 0; i < Math.min(d1.length, d2.length); i++) {
            sum += Math.pow(d1[i] - d2[i], 2);
        }
        return Math.sqrt(sum);
    }
}