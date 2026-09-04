package kz.janapost.scenariorunner.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Gates every request under /api/** except /api/auth/login (excluded in WebConfig).
 * Expects {@code Authorization: Bearer <token>}; on success the calling username
 * is stashed on the request so controllers can read it if they need to.
 */
@RequiredArgsConstructor
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final JwtService jwtService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            // CORS preflight — the browser never attaches Authorization to this one;
            // let Spring's CORS handling answer it before auth is ever relevant.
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
            // response already committed or client disconnected — nothing more to do
        }
        return false;
    }
}
