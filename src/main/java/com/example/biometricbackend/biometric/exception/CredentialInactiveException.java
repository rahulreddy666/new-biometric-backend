package com.example.biometricbackend.biometric.exception;

public class CredentialInactiveException extends RuntimeException {
    public CredentialInactiveException(String message) {
        super(message);
    }
}
