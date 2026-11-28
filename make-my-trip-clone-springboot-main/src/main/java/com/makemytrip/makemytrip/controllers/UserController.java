package com.makemytrip.makemytrip.controllers;

import com.makemytrip.makemytrip.models.Users;
import com.makemytrip.makemytrip.services.AuthSessionService;
import com.makemytrip.makemytrip.services.UserServices;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class UserController {

    @Autowired
    private UserServices userServices;

    @Autowired
    private AuthSessionService authSessionService;

    public static class LoginRequest {
        private String email;
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    @PostMapping("/user/login")
    public ResponseEntity<Users> login(
            HttpServletRequest request,
            @RequestBody(required = false) LoginRequest loginRequest,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password) {
        String resolvedEmail = loginRequest != null && loginRequest.getEmail() != null ? loginRequest.getEmail() : email;
        String resolvedPassword = loginRequest != null && loginRequest.getPassword() != null ? loginRequest.getPassword() : password;
        if (resolvedEmail == null || resolvedPassword == null) {
            return ResponseEntity.badRequest().build();
        }
        Users user = userServices.login(resolvedEmail, resolvedPassword);
        if (user != null) {
            String token = authSessionService.createSession(user);
            String csrf = authSessionService.getOrCreateCsrfToken(token);

            boolean isSecure = determineIsSecure(request);
            ResponseCookie sessionCookie = authSessionService.createSessionCookie(token, isSecure);
            ResponseCookie csrfCookie = authSessionService.createCsrfCookie(csrf, isSecure);

            // Hide raw session token from JSON response body to protect against XSS/script scraping
            user.setToken(null);

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, sessionCookie.toString())
                    .header(HttpHeaders.SET_COOKIE, csrfCookie.toString())
                    .body(user);
        }
        return ResponseEntity.status(401).build();
    }

    @PostMapping("/user/signup")
    public ResponseEntity<Users> signup(
            HttpServletRequest request,
            @RequestBody Users user) {
        Users registered = userServices.signup(user);
        if (registered != null) {
            String token = authSessionService.createSession(registered);
            String csrf = authSessionService.getOrCreateCsrfToken(token);

            boolean isSecure = determineIsSecure(request);
            ResponseCookie sessionCookie = authSessionService.createSessionCookie(token, isSecure);
            ResponseCookie csrfCookie = authSessionService.createCsrfCookie(csrf, isSecure);

            registered.setToken(null);

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, sessionCookie.toString())
                    .header(HttpHeaders.SET_COOKIE, csrfCookie.toString())
                    .body(registered);
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/user/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        String token = authSessionService.extractTokenFromRequest(request);
        if (token != null) {
            authSessionService.invalidateSession(token);
        }

        boolean isSecure = determineIsSecure(request);
        ResponseCookie clearSession = authSessionService.clearSessionCookie(isSecure);
        ResponseCookie clearCsrf = authSessionService.clearCsrfCookie(isSecure);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearSession.toString())
                .header(HttpHeaders.SET_COOKIE, clearCsrf.toString())
                .body(Map.of("message", "Logged out successfully"));
    }

    @GetMapping({"/auth/csrf", "/user/csrf"})
    public ResponseEntity<Map<String, String>> getCsrfToken(HttpServletRequest request) {
        String token = authSessionService.extractTokenFromRequest(request);
        String csrf;
        if (token != null) {
            csrf = authSessionService.getOrCreateCsrfToken(token);
        } else {
            // Unauthenticated guest CSRF token for safe forms
            csrf = "csrf_guest_" + java.util.UUID.randomUUID().toString().replace("-", "");
        }

        boolean isSecure = determineIsSecure(request);
        ResponseCookie csrfCookie = authSessionService.createCsrfCookie(csrf, isSecure);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, csrfCookie.toString())
                .body(Map.of("csrfToken", csrf));
    }

    private boolean determineIsSecure(HttpServletRequest request) {
        return request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
    }

    @GetMapping("/user/email")
    public ResponseEntity<Users> getuserbyemail(
            HttpServletRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam String email) {
        Users user = userServices.getUserByEmail(email);
        if (user != null) {
            // Keep token null in JSON body to preserve HttpOnly cookie security
            user.setToken(null);
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/user/edit")
    public Users editprofile(
            HttpServletRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam String id,
            @RequestBody Users updatedUser) {
        Users saved = userServices.editprofile(id, updatedUser);
        if (saved != null) {
            saved.setToken(null);
        }
        return saved;
    }
}
