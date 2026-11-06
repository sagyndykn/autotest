package kz.janapost.scenariorunner.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "scenario_runs")
public class ScenarioRun {

    @Id
    private String id;

    @Indexed
    private String scenarioId;
    private String scenarioName;

    @Indexed
    private ScenarioRunStatus status;
    private RunOutcome executionOutcome;
    private RunOutcome validationOutcome;

    @Indexed
    private Instant startedAt;
    private Instant completedAt;
    private long durationMs;

    private int totalSteps;
    private int activeSteps;
    private int executedSteps;
    private int skippedSteps;
    private int passedRules;
    private int totalRules;

    private List<ScenarioRunStep> steps = new ArrayList<>();
}
