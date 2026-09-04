package kz.janapost.scenariorunner.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.core.env.Environment;
import java.util.Arrays;

/**
 * Verifies the JWT that gates every protected endpoint. This service never
 * issues tokens itself — auth-service does, using the same shared secret — it
 * only checks that a token handed to it is genuine and still valid.
 */
@Service
public class JwtService {

    private final Algorithm algorithm;

    public JwtService(@Value("${jwt.secret}") String secret, Environment environment) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET must be configured");
        }
        boolean production = Arrays.stream(environment.getActiveProfiles()).anyMatch(profile -> profile.equalsIgnoreCase("prod") || profile.equalsIgnoreCase("production"));
        if (production && secret.startsWith("dev-only-")) {
            throw new IllegalStateException("Set a private JWT_SECRET before starting with the production profile");
        }
        this.algorithm = Algorithm.HMAC256(secret);
    }

    /** Returns the jpid the token was issued for, or null if the token is invalid/expired. */
    public String verifyAndGetUsername(String token) {
        try {
            DecodedJWT decoded = JWT.require(algorithm).build().verify(token);
            return decoded.getSubject();
        } catch (JWTVerificationException e) {
            return null;
        }
    }
}
