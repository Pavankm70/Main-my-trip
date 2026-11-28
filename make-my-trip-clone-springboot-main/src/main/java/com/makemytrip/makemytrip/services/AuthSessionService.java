package com.makemytrip.makemytrip.services;

import com.makemytrip.makemytrip.exceptions.UnauthorizedException;
import com.makemytrip.makemytrip.models.Users;
import com.makemytrip.makemytrip.repositories.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthSessionService {

    public static final String SESSION_COOKIE_NAME = "MK_SESSION";
    public static final String CSRF_COOKIE_NAME = "XSRF-TOKEN";
    public static final String CSRF_HEADER_NAME = "X-CSRF-TOKEN";

    public static class SessionData {
        private final String userId;
        private final String role;
        private final Instant createdAt;

        public SessionData(String userId, String role) {
            this.userId = userId;
            this.role = role;
            this.createdAt = Instant.now();
        }

        public String getUserId() {
            return userId;
        }

        public String getRole() {
            return role;
        }

        public Instant getCreatedAt() {
            return createdAt;
        }
    }

    private final Map<String, SessionData> activeSessions = new ConcurrentHashMap<>();
    private final Map<String, String> userTokens = new ConcurrentHashMap<>();
    private final Map<String, String> sessionCsrfTokens = new ConcurrentHashMap<>();

    @Autowired
    private UserRepository userRepository;

    /**
     * Creates an authenticated server-side session for a user and returns a cryptographically secure token.
     */
    public String createSession(Users user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("Cannot create session for null or unsaved user");
        }
        String token = "mk_sess_" + UUID.randomUUID().toString().replace("-", "");
        activeSessions.put(token, new SessionData(user.getId(), user.getRole()));
        userTokens.put(user.getId(), token);

        // Generate paired CSRF token
        String csrfToken = "csrf_" + UUID.randomUUID().toString().replace("-", "");
        sessionCsrfTokens.put(token, csrfToken);

        user.setToken(token);
        return token;
    }

    public String getOrCreateCsrfToken(String sessionToken) {
        if (sessionToken == null) {
            return null;
        }
        return sessionCsrfTokens.computeIfAbsent(sessionToken, k -> "csrf_" + UUID.randomUUID().toString().replace("-", ""));
    }

    public boolean validateCsrfToken(HttpServletRequest request, String sessionToken) {
        if (request == null || sessionToken == null) {
            return false;
        }
        String expectedCsrf = sessionCsrfTokens.get(sessionToken);
        if (expectedCsrf == null) {
            return false;
        }
        String headerCsrf = request.getHeader(CSRF_HEADER_NAME);
        if (headerCsrf == null || headerCsrf.trim().isEmpty()) {
            headerCsrf = request.getHeader("X-XSRF-TOKEN");
        }
        return headerCsrf != null && headerCsrf.trim().equals(expectedCsrf);
    }

    public ResponseCookie createSessionCookie(String token, boolean isSecure) {
        return ResponseCookie.from(SESSION_COOKIE_NAME, token)
                .httpOnly(true)
                .secure(isSecure)
                .path("/")
                .sameSite("Lax")
                .maxAge(7 * 24 * 3600)
                .build();
    }

    public ResponseCookie clearSessionCookie(boolean isSecure) {
        return ResponseCookie.from(SESSION_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(isSecure)
                .path("/")
                .sameSite("Lax")
                .maxAge(0)
                .build();
    }

    public ResponseCookie createCsrfCookie(String csrfToken, boolean isSecure) {
        return ResponseCookie.from(CSRF_COOKIE_NAME, csrfToken)
                .httpOnly(false) // Intentionally accessible to JS so Axios can read & include in headers
                .secure(isSecure)
                .path("/")
                .sameSite("Lax")
                .maxAge(7 * 24 * 3600)
                .build();
    }

    public ResponseCookie clearCsrfCookie(boolean isSecure) {
        return ResponseCookie.from(CSRF_COOKIE_NAME, "")
                .httpOnly(false)
                .secure(isSecure)
                .path("/")
                .sameSite("Lax")
                .maxAge(0)
                .build();
    }

    /**
     * Retrieves the active session token for a given user ID, if one exists.
     */
    public String getActiveTokenForUser(String userId) {
        if (userId == null) {
            return null;
        }
        return userTokens.get(userId);
    }

    /**
     * Resolves the token string from the Authorization header or fallback to current request cookies.
     */
    public String extractToken(String authHeader) {
        if (authHeader != null && !authHeader.trim().isEmpty()) {
            String trimmed = authHeader.trim();
            if (trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
                return trimmed.substring(7).trim();
            }
            return trimmed;
        }
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                return extractTokenFromRequest(attrs.getRequest());
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public String extractTokenFromRequest(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        // 1. Check cookies first (preferred for browser security)
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if (SESSION_COOKIE_NAME.equals(c.getName()) && c.getValue() != null && !c.getValue().isEmpty()) {
                    return c.getValue();
                }
            }
        }
        // 2. Check Authorization header
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && !authHeader.trim().isEmpty()) {
            String trimmed = authHeader.trim();
            if (trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
                return trimmed.substring(7).trim();
            }
            return trimmed;
        }
        return null;
    }

    public Users authenticate() {
        return authenticate((String) null);
    }

    public Users authenticate(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        return resolveUserFromToken(token);
    }

    public Users authenticate(String authHeader) {
        String token = extractToken(authHeader);
        return resolveUserFromToken(token);
    }

    private Users resolveUserFromToken(String token) {
        if (token == null || token.isEmpty()) {
            throw new UnauthorizedException("Authentication required: Missing Authorization session or token.");
        }

        String userId = null;
        SessionData session = activeSessions.get(token);
        if (session != null) {
            userId = session.getUserId();
        } else {
            // Check if token directly matches a verified user ID in MongoDB (backward compatibility support)
            Optional<Users> userById = userRepository.findById(token);
            if (userById.isPresent()) {
                userId = userById.get().getId();
                // Cache into active sessions
                activeSessions.put(token, new SessionData(userId, userById.get().getRole()));
                userTokens.put(userId, token);
                sessionCsrfTokens.computeIfAbsent(token, k -> "csrf_" + UUID.randomUUID().toString().replace("-", ""));
            }
        }

        if (userId == null) {
            throw new UnauthorizedException("Invalid or expired session token.");
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User associated with session not found."));
    }

    public Users authenticateAdmin() {
        return authenticateAdmin((String) null);
    }

    public Users authenticateAdmin(HttpServletRequest request) {
        Users user = authenticate(request);
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new SecurityException("Forbidden: Administrative privileges required.");
        }
        return user;
    }

    public Users authenticateAdmin(String authHeader) {
        Users user = authenticate(authHeader);
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new SecurityException("Forbidden: Administrative privileges required.");
        }
        return user;
    }

    /**
     * Removes an active session and cleans up associated state.
     */
    public void invalidateSession(String token) {
        if (token != null) {
            SessionData session = activeSessions.remove(token);
            if (session != null) {
                userTokens.remove(session.getUserId());
            }
            sessionCsrfTokens.remove(token);
        }
    }
}
