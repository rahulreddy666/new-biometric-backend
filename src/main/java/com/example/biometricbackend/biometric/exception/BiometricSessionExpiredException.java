package com.example.biometricbackend.biometric.exception;

public class BiometricSessionExpiredException extends RuntimeException {
    public BiometricSessionExpiredException(String message) {
        super(message);
    }
}
