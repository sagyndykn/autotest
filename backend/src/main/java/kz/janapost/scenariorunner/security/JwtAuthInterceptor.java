package kz.janapost.scenariorunner.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.HandlerInterceptor;

@RequiredArgsConstructor
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final JwtService jwtService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            return unauthorized(response, "Missing bearer token");
        }

        String username = jwtService.verifyAndGetUsername(header.substring("Bearer ".length()));
        if (username == null) {
            return unauthorized(response, "Invalid or expired token");
        }

        request.setAttribute("username", username);
        return true;
    }

    private boolean unauthorized(HttpServletResponse response, String message) {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        try {
            response.getWriter().write("{\"message\":\"" + message + "\"}");
        } catch (Exception ignored) {
        }
        return false;
    }
}
