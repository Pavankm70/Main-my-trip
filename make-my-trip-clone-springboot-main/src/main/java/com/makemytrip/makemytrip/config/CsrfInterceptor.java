package com.makemytrip.makemytrip.config;

import com.makemytrip.makemytrip.services.AuthSessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.Set;

@Component
public class CsrfInterceptor implements HandlerInterceptor {

    @Autowired
    private AuthSessionService authSessionService;

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");
    private static final Set<String> EXEMPT_PATHS = Set.of(
            "/user/login",
            "/user/signup",
            "/user/logout",
            "/auth/csrf",
            "/user/csrf"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (SAFE_METHODS.contains(request.getMethod().toUpperCase())) {
            return true;
        }

        String path = request.getRequestURI();
        for (String exempt : EXEMPT_PATHS) {
            if (path.equals(exempt) || path.startsWith(exempt + "/")) {
                return true;
            }
        }

        // Static files or upload retrieval exempt
        if (path.startsWith("/uploads/")) {
            return true;
        }

        // Check if request carries a session cookie (MK_SESSION)
        boolean hasSessionCookie = request.getCookies() != null &&
                Arrays.stream(request.getCookies())
                        .anyMatch(c -> AuthSessionService.SESSION_COOKIE_NAME.equals(c.getName()) && c.getValue() != null && !c.getValue().isEmpty());

        if (hasSessionCookie) {
            String sessionToken = authSessionService.extractTokenFromRequest(request);
            if (sessionToken != null) {
                boolean valid = authSessionService.validateCsrfToken(request, sessionToken);
                if (!valid) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\": \"Invalid or missing CSRF token\"}");
                    return false;
                }
            }
        }
        return true;
    }
}

