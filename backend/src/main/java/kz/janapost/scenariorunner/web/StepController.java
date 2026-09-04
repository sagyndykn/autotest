package kz.janapost.scenariorunner.web;

import kz.janapost.scenariorunner.domain.Step;
import kz.janapost.scenariorunner.dto.ExecutionReport;
import kz.janapost.scenariorunner.service.ExecutionService;
import kz.janapost.scenariorunner.service.StepService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequiredArgsConstructor
@Tag(name = "Scenario steps")
@SecurityRequirement(name = "bearerAuth")
public class StepController {

    private final StepService stepService;
    private final ExecutionService executionService;

    @GetMapping("/api/scenarios/{scenarioId}/steps")
    public List<Step> getStepsForScenario(@PathVariable String scenarioId) {
        return stepService.findByScenario(scenarioId);
    }

    @PostMapping("/api/scenarios/{scenarioId}/steps")
    public ResponseEntity<Step> createStep(@PathVariable String scenarioId, @Valid @RequestBody Step step) {
        Step created = stepService.create(scenarioId, step);
        return ResponseEntity.status(201).body(created);
    }

    @GetMapping("/api/steps/{id}")
    public Step getStep(@PathVariable String id) {
        return stepService.findById(id);
    }

    @PutMapping("/api/steps/{id}")
    public Step updateStep(@PathVariable String id, @Valid @RequestBody Step step) {
        return stepService.update(id, step);
    }

    @DeleteMapping("/api/steps/{id}")
    public ResponseEntity<Void> deleteStep(@PathVariable String id) {
        stepService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/steps/{id}/run")
    public ExecutionReport runStep(@PathVariable String id) {
        return executionService.run(id);
    }
}
