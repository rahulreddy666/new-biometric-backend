package com.example.biometricbackend.biometric.repository;

import com.example.biometricbackend.biometric.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GuestRepository extends JpaRepository<Guest, Long> {

    Optional<Guest> findByGuestId(String guestId);

    Optional<Guest> findByGuestIdAndIsActiveTrue(String guestId);

    List<Guest> findAllByIsActiveTrue();

    List<Guest> findByBiometricTypeAndIsActiveTrue(String biometricType);

    // ✅ CHANGED: prefix updated from 'abs-int-%' to 'ABS-INT-%'
    // SUBSTRING starts at position 9 to extract the numeric sequence
    @Query("SELECT MAX(CAST(SUBSTRING(g.guestId, 9) AS int)) FROM Guest g WHERE g.guestId LIKE 'ABS-INT-%'")
    Integer findMaxInternSequence();
}