package kz.janapost.authservice.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

/**
 * Issues the JWT this service hands back to callers. Verification happens on
 * the other end (scenario-runner's interceptor) using the same shared secret —
 * this service never needs to verify its own tokens.
 */
@Service
public class JwtService {

    private final Algorithm algorithm;
    private final long expireSeconds;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expire-seconds}") long expireSeconds) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.expireSeconds = expireSeconds;
    }

    public String issueToken(String jpid) {
        Instant now = Instant.now();
        return JWT.create()
                .withSubject(jpid)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(expireSeconds)))
                .sign(algorithm);
    }
}
