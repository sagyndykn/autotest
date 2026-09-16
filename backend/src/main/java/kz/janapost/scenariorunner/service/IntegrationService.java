package kz.janapost.scenariorunner.service;

import kz.janapost.scenariorunner.domain.Integration;
import kz.janapost.scenariorunner.exception.NotFoundException;
import kz.janapost.scenariorunner.repository.IntegrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IntegrationService {
    private final IntegrationRepository integrationRepository;
    private final MerchantApiClient merchant;
    private final PayloadAdapter adapter;

    public List<Integration> findAll() { return integrationRepository.findAll(); }
    public Integration findById(String id) {
        return integrationRepository.findById(id).orElseThrow(() -> new NotFoundException("Integration not found: " + id));
    }
    public Integration create(Integration input) {
        Integration candidate = candidate(input, null);
        merchant.verify(candidate);
        Instant now = Instant.now();
        candidate.setVerifiedAt(now);
        candidate.setCreatedAt(now);
        candidate.setUpdatedAt(now);
        return integrationRepository.save(candidate);
    }
    public Integration update(String id, Integration input) {
        Integration existing = findById(id);
        Integration candidate = candidate(input, existing);
        merchant.verify(candidate);
        candidate.setId(id);
        candidate.setCreatedAt(existing.getCreatedAt());
        candidate.setVerifiedAt(Instant.now());
        candidate.setUpdatedAt(candidate.getVerifiedAt());
        return integrationRepository.save(candidate);
    }
    public Object adapt(String id, Object payload) {
        return adapter.adapt(payload, findById(id).getFieldMappings());
    }
    public void delete(String id) { findById(id); integrationRepository.deleteById(id); }

    private Integration candidate(Integration input, Integration existing) {
        String name = input.getName() == null ? "" : input.getName().trim();
        if (!name.matches("[A-Za-z0-9][A-Za-z0-9_-]{0,63}"))
            throw new IllegalArgumentException("Platform name must contain 1-64 letters, digits, underscores or hyphens");
        String id = existing == null ? null : existing.getId();
        if (integrationRepository.findAll().stream().anyMatch(other -> other.getName().equalsIgnoreCase(name) && !other.getId().equals(id)))
            throw new IllegalArgumentException("An integration with this name already exists");
        String secret = input.getSecret();
        if (secret == null && existing != null) secret = existing.getSecret();
        if (secret == null || secret.isBlank()) throw new IllegalArgumentException("Integration secret is required");
        Integration candidate = new Integration();
        candidate.setName(name);
        candidate.setSecret(secret);
        candidate.setBaseUrl(merchant.endpoint(name));
        return candidate;
    }
}
