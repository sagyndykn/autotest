package kz.janapost.scenariorunner.service;

import kz.janapost.scenariorunner.domain.Integration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.http.*;
import java.net.URI;
import java.time.Duration;
import java.util.Map;

@Component
public class MerchantApiClient {
    private final MerchantRequestSigner signer;
    private final RestTemplate http;
    private final String baseUrl;

    public MerchantApiClient(MerchantRequestSigner signer, RestTemplateBuilder builder,
            @Value("${integrations.merchant.base-url:http://81.70.59.214:8443}") String baseUrl) {
        this.signer = signer;
        URI uri = URI.create(baseUrl);
        if (!("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) || uri.getHost() == null
                || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null)
            throw new IllegalArgumentException("Invalid Merchant API base URL configuration");
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.http = builder.setConnectTimeout(Duration.ofSeconds(10)).setReadTimeout(Duration.ofSeconds(10)).build();
    }

    public String endpoint(String name) {
        return baseUrl + "/merchant-api/" + name + "/mode1/order/pre_create";
    }

    public void verify(Integration integration) {
        Object payload = Map.of("ping", "test");
        HttpHeaders headers = new HttpHeaders();
        signer.headers(integration.getName(), integration.getSecret(), payload, System.currentTimeMillis()).forEach(headers::set);
        try {
            ResponseEntity<Map> response = http.postForEntity(integration.getBaseUrl(), new HttpEntity<>(payload, headers), Map.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null || response.getBody().containsKey("error"))
                throw new IllegalArgumentException("Integration verification failed: Merchant API rejected the signed ping");
        } catch (RestClientException ex) {
            throw new IllegalArgumentException("Integration verification failed: check the platform name, secret and Merchant API availability");
        }
    }
}
