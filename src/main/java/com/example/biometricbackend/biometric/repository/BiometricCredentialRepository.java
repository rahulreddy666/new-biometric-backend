package com.example.biometricbackend.biometric.repository;

import com.example.biometricbackend.biometric.entity.BiometricCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BiometricCredentialRepository extends JpaRepository<BiometricCredential, Long> {
    List<BiometricCredential> findByEmployeeId(String employeeId);
    Optional<BiometricCredential> findByEmployeeIdAndCredentialType(
            String employeeId, BiometricCredential.CredentialType credentialType);
    List<BiometricCredential> findByCredentialTypeAndActiveTrue(BiometricCredential.CredentialType credentialType);
    boolean existsByEmployeeIdAndCredentialType(String employeeId, BiometricCredential.CredentialType credentialType);
}
