package com.example.biometricbackend;

import com.example.biometricbackend.biometric.entity.Guest;
import com.example.biometricbackend.biometric.service.GuestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/guest")
@CrossOrigin(origins = "*")
public class GuestController {

    @Autowired
    private GuestService guestService;

    // ══════════════════════════════════════════════════════
    //  POST /api/guest/register
    //  Body: { name, biometricType, pin, confirmPin,
    //          faceDescriptor, irisDescriptor }
    // ══════════════════════════════════════════════════════
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @RequestBody Map<String, String> body) {

        Map<String, Object> result = guestService.registerGuest(
            body.get("name"),
            body.get("biometricType"),
            body.get("pin"),
            body.get("confirmPin"),
            body.get("faceDescriptor"),
            body.get("irisDescriptor")
        );
        boolean success = Boolean.TRUE.equals(result.get("success"));
        return success
            ? ResponseEntity.ok(result)
            : ResponseEntity.badRequest().body(result);
    }

    // ══════════════════════════════════════════════════════
    //  POST /api/guest/login/face
    //  Body: { guestId, liveDescriptor }
    // ══════════════════════════════════════════════════════
    @PostMapping("/login/face")
    public ResponseEntity<Map<String, Object>> loginFace(
            @RequestBody Map<String, String> body) {

        Map<String, Object> result = guestService.loginWithFace(
            body.get("guestId"),
            body.get("liveDescriptor")
        );
        boolean success = Boolean.TRUE.equals(result.get("success"));
        return success
            ? ResponseEntity.ok(result)
            : ResponseEntity.badRequest().body(result);
    }

    // ══════════════════════════════════════════════════════
    //  POST /api/guest/login/iris
    //  Body: { guestId, liveDescriptor }
    // ══════════════════════════════════════════════════════
    @PostMapping("/login/iris")
    public ResponseEntity<Map<String, Object>> loginIris(
            @RequestBody Map<String, String> body) {

        Map<String, Object> result = guestService.loginWithIris(
            body.get("guestId"),
            body.get("liveDescriptor")
        );
        boolean success = Boolean.TRUE.equals(result.get("success"));
        return success
            ? ResponseEntity.ok(result)
            : ResponseEntity.badRequest().body(result);
    }

    // ══════════════════════════════════════════════════════
    //  POST /api/guest/login/pin
    //  Body: { guestId, pin }
    // ══════════════════════════════════════════════════════
    @PostMapping("/login/pin")
    public ResponseEntity<Map<String, Object>> loginPin(
            @RequestBody Map<String, String> body) {

        Map<String, Object> result = guestService.loginWithPin(
            body.get("guestId"),
            body.get("pin")
        );
        boolean success = Boolean.TRUE.equals(result.get("success"));
        return success
            ? ResponseEntity.ok(result)
            : ResponseEntity.badRequest().body(result);
    }

    // ══════════════════════════════════════════════════════
    //  GET /api/guest/all
    // ══════════════════════════════════════════════════════
    @GetMapping("/all")
    public ResponseEntity<List<Guest>> getAllGuests() {
        return ResponseEntity.ok(guestService.getAllGuests());
    }

    // ══════════════════════════════════════════════════════
    //  GET /api/guest/type/{biometricType}
    // ══════════════════════════════════════════════════════
    @GetMapping("/type/{biometricType}")
    public ResponseEntity<List<Guest>> getByType(
            @PathVariable String biometricType) {
        return ResponseEntity.ok(guestService.getGuestsByType(biometricType));
    }

    // ══════════════════════════════════════════════════════
    //  GET /api/guest/{guestId}
    // ══════════════════════════════════════════════════════
    @GetMapping("/{guestId}")
    public ResponseEntity<Map<String, Object>> getById(
            @PathVariable String guestId) {
        Map<String, Object> result = guestService.getGuestById(guestId);
        boolean success = Boolean.TRUE.equals(result.get("success"));
        return success
            ? ResponseEntity.ok(result)
            : ResponseEntity.notFound().build();
    }

    // ══════════════════════════════════════════════════════
    //  PUT /api/guest/deactivate/{guestId}
    // ══════════════════════════════════════════════════════
    @PutMapping("/deactivate/{guestId}")
    public ResponseEntity<Map<String, Object>> deactivate(
            @PathVariable String guestId) {
        Map<String, Object> result = guestService.deactivateGuest(guestId);
        boolean success = Boolean.TRUE.equals(result.get("success"));
        return success
            ? ResponseEntity.ok(result)
            : ResponseEntity.notFound().build();
    }

    // ══════════════════════════════════════════════════════
    //  DELETE /api/guest/{guestId}
    // ══════════════════════════════════════════════════════
    @DeleteMapping("/{guestId}")
    public ResponseEntity<Map<String, Object>> delete(
            @PathVariable String guestId) {
        Map<String, Object> result = guestService.deleteGuest(guestId);
        boolean success = Boolean.TRUE.equals(result.get("success"));
        return success
            ? ResponseEntity.ok(result)
            : ResponseEntity.notFound().build();
    }
}