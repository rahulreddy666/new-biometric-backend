package com.example.biometricbackend;

import com.example.biometricbackend.biometric.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    private static final String COOKIE_NAME    = "biometric_session";
    private static final int    COOKIE_MAX_AGE = 8 * 60 * 60;

    @PostMapping("/session")
    public ResponseEntity<Map<String, Object>> createSession(
            @RequestBody Map<String, Object> request,
            HttpServletResponse response) {

        Map<String, Object> result = new HashMap<>();
        try {
            String employeeId = (String) request.get("employeeId");
            Object credIdObj  = request.get("credentialId");
            String loginType  = (String) request.getOrDefault("loginType", "FACE");
            String role       = (String) request.getOrDefault("role", "EMPLOYEE");
            String name       = (String) request.getOrDefault("name", employeeId);

            if (employeeId == null || employeeId.isBlank()) {
                result.put("success", false);
                result.put("message", "employeeId is required");
                return ResponseEntity.badRequest().body(result);
            }

            Long credentialId = credIdObj != null
                    ? Long.valueOf(credIdObj.toString()) : 0L;

            String token = jwtUtil.generateToken(
                    employeeId, credentialId, loginType, role, name);

            Cookie cookie = new Cookie(COOKIE_NAME, token);
            cookie.setHttpOnly(true);
            cookie.setSecure(false);
            cookie.setPath("/");
            cookie.setMaxAge(COOKIE_MAX_AGE);
            response.addCookie(cookie);

            result.put("success",      true);
            result.put("message",      "Session created");
            result.put("employeeId",   employeeId);
            result.put("loginType",    loginType);
            result.put("role",         role);
            result.put("name",         name);
            result.put("credentialId", credentialId);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Failed to create session: " + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(
            HttpServletRequest request) {

        Map<String, Object> result = new HashMap<>();
        try {
            String token = extractTokenFromCookies(request);

            if (token == null) {
                result.put("success",  false);
                result.put("loggedIn", false);
                result.put("message",  "No session found");
                return ResponseEntity.status(401).body(result);
            }

            if (!jwtUtil.isTokenValid(token)) {
                result.put("success",  false);
                result.put("loggedIn", false);
                result.put("message",  "Session expired. Please login again.");
                return ResponseEntity.status(401).body(result);
            }

            Claims claims = jwtUtil.validateToken(token);

            result.put("success",      true);
            result.put("loggedIn",     true);
            result.put("employeeId",   claims.getSubject());
            result.put("credentialId", claims.get("credentialId"));
            result.put("loginType",    claims.get("loginType"));
            result.put("role",         claims.get("role"));
            result.put("name",         claims.get("name"));
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            result.put("success",  false);
            result.put("loggedIn", false);
            result.put("message",  "Invalid session: " + e.getMessage());
            return ResponseEntity.status(401).body(result);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie(COOKIE_NAME, "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Logged out successfully");
        return ResponseEntity.ok(result);
    }

    private String extractTokenFromCookies(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        return Arrays.stream(cookies)
                .filter(c -> COOKIE_NAME.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }
}