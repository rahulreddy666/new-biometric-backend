package com.example.biometricbackend.biometric.service;

import com.example.biometricbackend.biometric.entity.Guest;

import java.util.List;
import java.util.Map;

public interface GuestService {

    // Register intern with biometric descriptor
    Map<String, Object> registerGuest(
        String name, String biometricType,
        String pin, String confirmPin,
        String faceDescriptor, String irisDescriptor
    );

    // Login — compare live descriptor against stored descriptor
    Map<String, Object> loginWithFace(String guestId, String liveDescriptor);
    Map<String, Object> loginWithIris(String guestId, String liveDescriptor);

    // PIN fallback login
    Map<String, Object> loginWithPin(String guestId, String pin);

    // CRUD
    Map<String, Object> getGuestById(String guestId);
    List<Guest> getAllGuests();
    List<Guest> getGuestsByType(String biometricType);
    Map<String, Object> deactivateGuest(String guestId);
    Map<String, Object> deleteGuest(String guestId);
}