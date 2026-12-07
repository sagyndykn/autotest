package kz.janapost.autotest.service.orders;

import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

@Service
public class OrderVerificationService {
    private static final Set<String> SUPPORTED_TARGETS = Set.of("ALI1688", "TEMU");
    private final RestTemplate http;
    private final String verificationBaseUrl;

    public OrderVerificationService(
            RestTemplate http,
            @Value("${orders.verification.base-url:}") String verificationBaseUrl) {
        this.http = http;
        this.verificationBaseUrl = normalizeBaseUrl(verificationBaseUrl);
    }

    public VerificationResult verify(VerificationRequest request) {
        String targetId = request.targetId().trim().toUpperCase();
        String mailNo = request.mailNo().trim();

        if (!SUPPORTED_TARGETS.contains(targetId)) {
            return result(mailNo, targetId, VerificationStatus.UNSUPPORTED,
                    "Database lookup is currently available for Ali1688 and Temu targets only.");
        }
        if (verificationBaseUrl.isBlank()) {
            return result(mailNo, targetId, VerificationStatus.NOT_CONFIGURED,
                    "Set ORDERS_VERIFICATION_BASE_URL to the read-only order lookup service.");
        }

        URI uri = UriComponentsBuilder.fromUriString(verificationBaseUrl)
                .path("/api/order/mailNo")
                .queryParam("mailNo", mailNo)
                .queryParam("type", targetId)
                .build()
                .encode()
                .toUri();

        try {
            ResponseEntity<Object> response = http.getForEntity(uri, Object.class);
            if (response.getStatusCode().is4xxClientError()) {
                return result(mailNo, targetId, VerificationStatus.ERROR,
                        "The order lookup service rejected the verification request.");
            }
            if (!response.getStatusCode().is2xxSuccessful()) {
                return result(mailNo, targetId, VerificationStatus.ERROR,
                        "The order lookup service returned an unsuccessful response.");
            }
            boolean found = hasRecord(response.getBody());
            return result(mailNo, targetId, found
                    ? VerificationStatus.FOUND : VerificationStatus.NOT_FOUND,
                    found
                            ? "The order was found in the platform database."
                            : "The order is not in the platform database yet. Run the lookup again after ingestion.");
        } catch (RestClientException | IllegalArgumentException ex) {
            return result(mailNo, targetId, VerificationStatus.ERROR,
                    "Could not reach the configured order lookup service.");
        }
    }

    private boolean hasRecord(Object body) {
        if (body == null) return false;
        if (body instanceof Collection<?> collection) return !collection.isEmpty();
        if (body instanceof Map<?, ?> map) return !map.isEmpty();
        if (body instanceof String value) return !value.isBlank() && !"null".equalsIgnoreCase(value.trim());
        return true;
    }

    private VerificationResult result(String mailNo, String targetId, VerificationStatus status, String message) {
        return new VerificationResult(mailNo, targetId, status, Instant.now(), message);
    }

    private String normalizeBaseUrl(String value) {
        String baseUrl = value == null ? "" : value.trim();
        if (baseUrl.isBlank()) return "";
        URI uri = URI.create(baseUrl);
        if (uri.getScheme() == null || !Set.of("http", "https").contains(uri.getScheme()) || uri.getHost() == null
                || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException("Invalid order verification base URL configuration");
        }
        return baseUrl.replaceAll("/+$", "");
    }

    public record VerificationRequest(@NotBlank String targetId, @NotBlank String mailNo) {}
    public record VerificationResult(String mailNo, String targetId, VerificationStatus status,
                                     Instant checkedAt, String message) {}
    public enum VerificationStatus { FOUND, NOT_FOUND, NOT_CONFIGURED, UNSUPPORTED, ERROR }
}
