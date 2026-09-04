package kz.janapost.scenariorunner.service.auth.impl;

import kz.janapost.scenariorunner.security.LoginRequest;
import kz.janapost.scenariorunner.security.LoginResponse;
import kz.janapost.scenariorunner.service.auth.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

/**
 * Forwards every login attempt to the standalone auth-service and relays back
 * whatever it decides — this service has no password of its own to check.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final WebClient webClient;

    public AuthServiceImpl(
            @Value("${auth-service.url}") String authServiceUrl,
            WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl(authServiceUrl).build();
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        try {
            Map<String, String> remote = webClient.post()
                    .uri("/auth/login")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (remote == null) {
                return null;
            }
            return new LoginResponse(remote.get("accessToken"), remote.get("jpid"));

        } catch (WebClientResponseException.Unauthorized e) {
            return null;
        }
    }
}
