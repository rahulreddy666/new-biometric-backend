package com.example.biometricbackend.biometric.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "guests")
public class Guest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "guest_id", nullable = false, unique = true, length = 20)
    private String guestId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    // FACE or IRIS
    @Column(name = "biometric_type", nullable = false, length = 20)
    private String biometricType;

    @Column(name = "pin_hash", nullable = false, length = 255)
    private String pinHash;

    // Stored as JSON string: "[0.123, 0.456, ...]" (128 floats for face-api.js)
    @Column(name = "face_descriptor", columnDefinition = "LONGTEXT")
    private String faceDescriptor;

    // Stored as JSON string: "[0.123, 0.456, ...]"
    @Column(name = "iris_descriptor", columnDefinition = "LONGTEXT")
    private String irisDescriptor;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ── Lifecycle ──────────────────────────────────────────
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Constructors ───────────────────────────────────────
    public Guest() {}

    public Guest(String guestId, String name, String biometricType, String pinHash) {
        this.guestId       = guestId;
        this.name          = name;
        this.biometricType = biometricType;
        this.pinHash       = pinHash;
        this.isActive      = true;
    }

    // ── Getters & Setters ──────────────────────────────────
    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }

    public String getGuestId()                   { return guestId; }
    public void setGuestId(String guestId)       { this.guestId = guestId; }

    public String getName()                      { return name; }
    public void setName(String name)             { this.name = name; }

    public String getBiometricType()             { return biometricType; }
    public void setBiometricType(String type)    { this.biometricType = type; }

    public String getPinHash()                   { return pinHash; }
    public void setPinHash(String pinHash)       { this.pinHash = pinHash; }

    public String getFaceDescriptor()            { return faceDescriptor; }
    public void setFaceDescriptor(String fd)     { this.faceDescriptor = fd; }

    public String getIrisDescriptor()            { return irisDescriptor; }
    public void setIrisDescriptor(String id)     { this.irisDescriptor = id; }

    public boolean isActive()                    { return isActive; }
    public void setActive(boolean active)        { this.isActive = active; }

    public LocalDateTime getCreatedAt()          { return createdAt; }
    public void setCreatedAt(LocalDateTime t)    { this.createdAt = t; }

    public LocalDateTime getUpdatedAt()          { return updatedAt; }
    public void setUpdatedAt(LocalDateTime t)    { this.updatedAt = t; }
}