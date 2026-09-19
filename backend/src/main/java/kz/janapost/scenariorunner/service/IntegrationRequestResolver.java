package kz.janapost.scenariorunner.service;

import kz.janapost.scenariorunner.domain.HttpRequestSpec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.beans.BeanUtils;
import java.net.URI;

@Component
@RequiredArgsConstructor
public class IntegrationRequestResolver {
    private final IntegrationService integrations;
    private final PayloadAdapter adapter;
    private final MerchantRequestSigner signer;

    public HttpRequestSpec resolve(HttpRequestSpec spec) {
        if (spec == null || spec.getIntegrationId() == null || spec.getIntegrationId().isBlank()) return spec;
        var integration = integrations.findById(spec.getIntegrationId());
        if (integration.getVerifiedAt() != null) {
            HttpRequestSpec resolved = new HttpRequestSpec();
            BeanUtils.copyProperties(spec, resolved);
            resolved.setMethod("POST");
            resolved.setUrl(integration.getBaseUrl());
            resolved.setBody(spec.getBody() == null ? java.util.Map.of() : spec.getBody());
            resolved.setHeaders(signer.headers(integration.getName(), integration.getSecret(), resolved.getBody(), System.currentTimeMillis()));
            return resolved;
        }
        String path = spec.getUrl();
        if (path == null || !path.startsWith("/") || path.startsWith("//") || path.contains("\\"))
            throw new IllegalArgumentException("An integration request needs a relative path starting with /");
        URI relative = URI.create(path);
        if (relative.getRawFragment() != null || relative.isAbsolute())
            throw new IllegalArgumentException("Invalid integration request path");
        HttpRequestSpec resolved = new HttpRequestSpec();
        BeanUtils.copyProperties(spec, resolved);
        resolved.setUrl(integration.getBaseUrl() + path);
        if (spec.getBody() != null) resolved.setBody(adapter.adapt(spec.getBody(), integration.getFieldMappings()));
        return resolved;
    }
}
