package com.example.biometricbackend.biometric.service;

import com.example.biometricbackend.biometric.entity.Guest;
import com.example.biometricbackend.biometric.repository.GuestRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class GuestServiceImpl implements GuestService {

    @Autowired
    private GuestRepository guestRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final double FACE_MATCH_THRESHOLD = 0.5;
    private static final double IRIS_MATCH_THRESHOLD = 0.4;

    // ══════════════════════════════════════════════════════
    //  ✅ CHANGED: Generate ABS-INT-001, ABS-INT-002 (UPPERCASE)
    // ══════════════════════════════════════════════════════
    private synchronized String generateNextGuestId() {
        Integer maxSeq = guestRepository.findMaxInternSequence();
        int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;
        return String.format("ABS-INT-%03d", nextSeq);
    }

    private double euclideanDistance(float[] a, float[] b) {
        if (a.length != b.length) return Double.MAX_VALUE;
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) {
            double diff = a[i] - b[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }

    private float[] parseDescriptor(String json) {
        try {
            double[] doubles = objectMapper.readValue(json, double[].class);
            float[] floats = new float[doubles.length];
            for (int i = 0; i < doubles.length; i++) floats[i] = (float) doubles[i];
            return floats;
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isValidPin(String pin) {
        return pin != null && pin.matches("\\d{4,10}");
    }

    private boolean isValidBiometricType(String type) {
        return "FACE".equalsIgnoreCase(type) || "IRIS".equalsIgnoreCase(type);
    }

    // ✅ CHANGED: Validate ABS-INT-001 format (uppercase)
    private boolean isValidGuestIdFormat(String guestId) {
        return guestId != null && guestId.matches("ABS-INT-\\d{3}");
    }

    // ══════════════════════════════════════════════════════
    //  REGISTER
    // ══════════════════════════════════════════════════════
    @Override
    public Map<String, Object> registerGuest(
            String name, String biometricType,
            String pin, String confirmPin,
            String faceDescriptor, String irisDescriptor) {

        Map<String, Object> response = new HashMap<>();

        if (name == null || name.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Full name is required.");
            return response;
        }
        if (name.trim().length() < 2 || name.trim().length() > 100) {
            response.put("success", false);
            response.put("message", "Name must be between 2 and 100 characters.");
            return response;
        }
        if (!isValidBiometricType(biometricType)) {
            response.put("success", false);
            response.put("message", "Biometric type must be FACE or IRIS.");
            return response;
        }
        if (!isValidPin(pin)) {
            response.put("success", false);
            response.put("message", "PIN must be 4 to 10 digits (numbers only).");
            return response;
        }
        if (!pin.equals(confirmPin)) {
            response.put("success", false);
            response.put("message", "PIN and Confirm PIN do not match.");
            return response;
        }
        if ("FACE".equalsIgnoreCase(biometricType)) {
            if (faceDescriptor == null || faceDescriptor.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Face scan is required for Face Recognition registration.");
                return response;
            }
            if (parseDescriptor(faceDescriptor) == null) {
                response.put("success", false);
                response.put("message", "Invalid face descriptor data. Please scan again.");
                return response;
            }
        }
        if ("IRIS".equalsIgnoreCase(biometricType)) {
            if (irisDescriptor == null || irisDescriptor.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Iris scan is required for Iris Scan registration.");
                return response;
            }
            if (parseDescriptor(irisDescriptor) == null) {
                response.put("success", false);
                response.put("message", "Invalid iris descriptor data. Please scan again.");
                return response;
            }
        }

        // ✅ CHANGED: ID is now uppercase e.g. ABS-INT-001
        String newGuestId = generateNextGuestId();
        String hashedPin  = passwordEncoder.encode(pin);
        String cleanName  = name.trim();

        Guest guest = new Guest(newGuestId, cleanName, biometricType.toUpperCase(), hashedPin);
        guest.setFaceDescriptor(faceDescriptor);
        guest.setIrisDescriptor(irisDescriptor);
        guestRepository.save(guest);

        response.put("success",       true);
        response.put("message",       "Intern registered successfully.");
        response.put("guestId",       newGuestId);
        response.put("name",          cleanName);
        response.put("biometricType", biometricType.toUpperCase());
        return response;
    }

    // ══════════════════════════════════════════════════════
    //  LOGIN — FACE RECOGNITION
    // ══════════════════════════════════════════════════════
    @Override
    public Map<String, Object> loginWithFace(String guestId, String liveDescriptor) {
        Map<String, Object> response = new HashMap<>();

        // ✅ CHANGED: toUpperCase() before validation and lookup
        String normalizedId = guestId != null ? guestId.toUpperCase().trim() : null;

        if (!isValidGuestIdFormat(normalizedId)) {
            response.put("success", false);
            response.put("message", "Invalid Intern ID format. Example: ABS-INT-001");
            return response;
        }
        if (liveDescriptor == null || liveDescriptor.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Face scan data is required.");
            return response;
        }

        // ✅ CHANGED: lookup using uppercase ID
        Optional<Guest> optGuest = guestRepository.findByGuestIdAndIsActiveTrue(normalizedId);
        if (optGuest.isEmpty()) {
            response.put("success", false);
            response.put("message", "Intern ID not found or account is inactive.");
            return response;
        }

        Guest guest = optGuest.get();

        if (!"FACE".equalsIgnoreCase(guest.getBiometricType())) {
            response.put("success", false);
            response.put("message", "This intern is registered with Iris Scan, not Face Recognition.");
            return response;
        }
        if (guest.getFaceDescriptor() == null || guest.getFaceDescriptor().isEmpty()) {
            response.put("success", false);
            response.put("message", "No face data registered for this intern. Please re-register.");
            return response;
        }

        float[] storedDesc = parseDescriptor(guest.getFaceDescriptor());
        float[] liveDesc   = parseDescriptor(liveDescriptor);

        if (storedDesc == null || liveDesc == null) {
            response.put("success", false);
            response.put("message", "Face descriptor error. Please try again.");
            return response;
        }

        double distance = euclideanDistance(storedDesc, liveDesc);
        if (distance > FACE_MATCH_THRESHOLD) {
            response.put("success",  false);
            response.put("message",  "Face not recognized. Please try again.");
            response.put("distance", distance);
            return response;
        }

        response.put("success",       true);
        response.put("message",       "Face recognition login successful.");
        response.put("guestId",       guest.getGuestId());
        response.put("name",          guest.getName());
        response.put("biometricType", guest.getBiometricType());
        response.put("loginMethod",   "FACE");
        response.put("distance",      distance);
        return response;
    }

    // ══════════════════════════════════════════════════════
    //  LOGIN — IRIS SCAN
    // ══════════════════════════════════════════════════════
    @Override
    public Map<String, Object> loginWithIris(String guestId, String liveDescriptor) {
        Map<String, Object> response = new HashMap<>();

        // ✅ CHANGED: toUpperCase() before validation and lookup
        String normalizedId = guestId != null ? guestId.toUpperCase().trim() : null;

        if (!isValidGuestIdFormat(normalizedId)) {
            response.put("success", false);
            response.put("message", "Invalid Intern ID format. Example: ABS-INT-001");
            return response;
        }
        if (liveDescriptor == null || liveDescriptor.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Iris scan data is required.");
            return response;
        }

        // ✅ CHANGED: lookup using uppercase ID
        Optional<Guest> optGuest = guestRepository.findByGuestIdAndIsActiveTrue(normalizedId);
        if (optGuest.isEmpty()) {
            response.put("success", false);
            response.put("message", "Intern ID not found or account is inactive.");
            return response;
        }

        Guest guest = optGuest.get();

        if (!"IRIS".equalsIgnoreCase(guest.getBiometricType())) {
            response.put("success", false);
            response.put("message", "This intern is registered with Face Recognition, not Iris Scan.");
            return response;
        }
        if (guest.getIrisDescriptor() == null || guest.getIrisDescriptor().isEmpty()) {
            response.put("success", false);
            response.put("message", "No iris data registered for this intern. Please re-register.");
            return response;
        }

        float[] storedDesc = parseDescriptor(guest.getIrisDescriptor());
        float[] liveDesc   = parseDescriptor(liveDescriptor);

        if (storedDesc == null || liveDesc == null) {
            response.put("success", false);
            response.put("message", "Iris descriptor error. Please try again.");
            return response;
        }

        double distance = euclideanDistance(storedDesc, liveDesc);
        if (distance > IRIS_MATCH_THRESHOLD) {
            response.put("success",  false);
            response.put("message",  "Iris not recognized. Please try again.");
            response.put("distance", distance);
            return response;
        }

        response.put("success",       true);
        response.put("message",       "Iris scan login successful.");
        response.put("guestId",       guest.getGuestId());
        response.put("name",          guest.getName());
        response.put("biometricType", guest.getBiometricType());
        response.put("loginMethod",   "IRIS");
        response.put("distance",      distance);
        return response;
    }

    // ══════════════════════════════════════════════════════
    //  LOGIN — PIN FALLBACK
    // ══════════════════════════════════════════════════════
    @Override
    public Map<String, Object> loginWithPin(String guestId, String pin) {
        Map<String, Object> response = new HashMap<>();

        // ✅ CHANGED: toUpperCase() before validation and lookup
        String normalizedId = guestId != null ? guestId.toUpperCase().trim() : null;

        if (!isValidGuestIdFormat(normalizedId)) {
            response.put("success", false);
            response.put("message", "Invalid Intern ID format. Example: ABS-INT-001");
            return response;
        }
        if (!isValidPin(pin)) {
            response.put("success", false);
            response.put("message", "PIN must be 4 to 10 digits.");
            return response;
        }

        // ✅ CHANGED: lookup using uppercase ID
        Optional<Guest> optGuest = guestRepository.findByGuestIdAndIsActiveTrue(normalizedId);
        if (optGuest.isEmpty()) {
            response.put("success", false);
            response.put("message", "Intern ID not found or account is inactive.");
            return response;
        }

        Guest guest = optGuest.get();
        if (!passwordEncoder.matches(pin, guest.getPinHash())) {
            response.put("success", false);
            response.put("message", "Incorrect PIN. Please try again.");
            return response;
        }

        response.put("success",       true);
        response.put("message",       "PIN login successful.");
        response.put("guestId",       guest.getGuestId());
        response.put("name",          guest.getName());
        response.put("biometricType", guest.getBiometricType());
        response.put("loginMethod",   "PIN");
        return response;
    }

    // ══════════════════════════════════════════════════════
    //  GET BY ID
    // ══════════════════════════════════════════════════════
    @Override
    public Map<String, Object> getGuestById(String guestId) {
        Map<String, Object> response = new HashMap<>();
        // ✅ CHANGED: toUpperCase() for lookup
        Optional<Guest> optGuest = guestRepository.findByGuestId(
                guestId != null ? guestId.toUpperCase().trim() : null);
        if (optGuest.isEmpty()) {
            response.put("success", false);
            response.put("message", "Intern not found: " + guestId);
            return response;
        }
        Guest g = optGuest.get();
        response.put("success",       true);
        response.put("guestId",       g.getGuestId());
        response.put("name",          g.getName());
        response.put("biometricType", g.getBiometricType());
        response.put("isActive",      g.isActive());
        response.put("createdAt",     g.getCreatedAt());
        return response;
    }

    @Override
    public List<Guest> getAllGuests() {
        return guestRepository.findAllByIsActiveTrue();
    }

    @Override
    public List<Guest> getGuestsByType(String biometricType) {
        return guestRepository.findByBiometricTypeAndIsActiveTrue(biometricType.toUpperCase());
    }

    @Override
    public Map<String, Object> deactivateGuest(String guestId) {
        Map<String, Object> response = new HashMap<>();
        // ✅ CHANGED: toUpperCase() for lookup
        Optional<Guest> optGuest = guestRepository.findByGuestId(
                guestId != null ? guestId.toUpperCase().trim() : guestId);
        if (optGuest.isEmpty()) {
            response.put("success", false);
            response.put("message", "Intern not found: " + guestId);
            return response;
        }
        Guest guest = optGuest.get();
        guest.setActive(false);
        guestRepository.save(guest);
        response.put("success", true);
        response.put("message", "Intern " + guestId + " deactivated successfully.");
        return response;
    }

    @Override
    public Map<String, Object> deleteGuest(String guestId) {
        Map<String, Object> response = new HashMap<>();
        // ✅ CHANGED: toUpperCase() for lookup
        Optional<Guest> optGuest = guestRepository.findByGuestId(
                guestId != null ? guestId.toUpperCase().trim() : guestId);
        if (optGuest.isEmpty()) {
            response.put("success", false);
            response.put("message", "Intern not found: " + guestId);
            return response;
        }
        guestRepository.delete(optGuest.get());
        response.put("success", true);
        response.put("message", "Intern " + guestId + " deleted successfully.");
        return response;
    }
}