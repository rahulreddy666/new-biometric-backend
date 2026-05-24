package com.example.biometricbackend.biometric.service;

import com.example.biometricbackend.biometric.entity.BiometricCredential;
import java.util.List;
import java.util.Map;

public interface BiometricCredentialService {

    Map<String, Object> registerCredential(String employeeId, String pin,
                                           BiometricCredential.CredentialType type, String descriptor);

    Map<String, Object> verifyFace(String employeeId, String pin, String descriptor);

    Map<String, Object> verifyIris(String employeeId, String pin, String descriptor);

    Map<String, Object> verifyPin(String employeeId, String pin);

    List<BiometricCredential> getCredentialsByEmployee(String employeeId);

    // ✅ NEW: Returns all active credentials for the device/credentials endpoint
    // Since credentials are not tied to a specific device in the DB schema,
    // this returns all ACTIVE credentials — the frontend filters by employeeId + type.
    Map<String, Object> getCredentialsByDevice(String deviceName);
}