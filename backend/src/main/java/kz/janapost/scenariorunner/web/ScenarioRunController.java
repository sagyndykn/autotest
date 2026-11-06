package kz.janapost.scenariorunner.web;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kz.janapost.scenariorunner.domain.ScenarioRun;
import kz.janapost.scenariorunner.dto.ScenarioRunSummary;
import kz.janapost.scenariorunner.service.ScenarioRunService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Scenario runs")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class ScenarioRunController {

    private final ScenarioRunService scenarioRunService;

    @PostMapping("/scenarios/{scenarioId}/runs")
    @Operation(summary = "Run a scenario", description = "Executes active steps in order and returns separate HTTP execution and validation outcomes. Execution stops after a step cannot be performed.")
    public ResponseEntity<ScenarioRun> runScenario(@PathVariable String scenarioId) {
        return ResponseEntity.status(201).body(scenarioRunService.run(scenarioId));
    }

    @GetMapping("/scenario-runs")
    @Operation(summary = "List recent scenario runs", description = "Returns up to 100 recent run summaries, newest first.")
    public List<ScenarioRunSummary> listRecentRuns(@RequestParam(defaultValue = "25") int limit) {
        return scenarioRunService.findRecent(limit);
    }

    @GetMapping("/scenario-runs/{runId}")
    @Operation(summary = "Get scenario run details", description = "Returns the saved run, including each step's HTTP response and validation results.")
    public ScenarioRun getRun(@PathVariable String runId) {
        return scenarioRunService.findById(runId);
    }
}
