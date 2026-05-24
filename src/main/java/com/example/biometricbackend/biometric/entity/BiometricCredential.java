package com.example.biometricbackend.biometric.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "biometric_credentials")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BiometricCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private String employeeId;

    @Column(name = "credential_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private CredentialType credentialType;

    @Column(name = "descriptor", columnDefinition = "LONGTEXT")
    private String descriptor;

    @Column(name = "pin_hash")
    private String pinHash;

    @Column(name = "active")
    private boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum CredentialType {
        FACE, IRIS, FINGERPRINT, PIN
    }
}
