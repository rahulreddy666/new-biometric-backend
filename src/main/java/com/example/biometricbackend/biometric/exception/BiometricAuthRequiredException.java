package com.example.biometricbackend.biometric.exception;

public class BiometricAuthRequiredException extends RuntimeException {
    public BiometricAuthRequiredException(String message) {
        super(message);
    }
}
