package kz.janapost.scenariorunner.web;

import kz.janapost.scenariorunner.domain.Scenario;
import kz.janapost.scenariorunner.service.ScenarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/scenarios")
@Tag(name = "Scenarios")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class ScenarioController {

    private final ScenarioService scenarioService;

    @GetMapping
    public List<Scenario> getAll() {
        return scenarioService.findAll();
    }

    @GetMapping("/{id}")
    public Scenario getOne(@PathVariable String id) {
        return scenarioService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Scenario> create(@Valid @RequestBody Scenario scenario) {
        Scenario created = scenarioService.create(scenario);
        return ResponseEntity.status(201).body(created);
    }

    @PutMapping("/{id}")
    public Scenario update(@PathVariable String id, @Valid @RequestBody Scenario scenario) {
        return scenarioService.update(id, scenario);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        scenarioService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
