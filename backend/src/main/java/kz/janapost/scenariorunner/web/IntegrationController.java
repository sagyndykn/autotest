package kz.janapost.scenariorunner.web;

import kz.janapost.scenariorunner.domain.Integration;
import kz.janapost.scenariorunner.service.IntegrationService;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/integrations")
@RequiredArgsConstructor
@Tag(name = "Integrations")
@SecurityRequirement(name = "bearerAuth")
public class IntegrationController {

    private final IntegrationService integrationService;

    @GetMapping
    public List<Integration> getAll() {
        return integrationService.findAll();
    }

    @PostMapping
    public ResponseEntity<Integration> create(@RequestBody Integration integration) {
        return ResponseEntity.status(201).body(integrationService.create(integration));
    }

    @GetMapping("/{id}")
    public Integration getOne(@PathVariable String id) {
        return integrationService.findById(id);
    }

    @PutMapping("/{id}")
    public Integration update(@PathVariable String id, @RequestBody Integration changes) {
        return integrationService.update(id, changes);
    }

    @PostMapping("/{id}/adapt")
    public Object adapt(@PathVariable String id, @RequestBody Object payload) {
        return integrationService.adapt(id, payload);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        integrationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
