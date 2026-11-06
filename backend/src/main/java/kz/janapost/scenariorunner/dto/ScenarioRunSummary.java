package kz.janapost.scenariorunner.dto;

import kz.janapost.scenariorunner.domain.RunOutcome;
import kz.janapost.scenariorunner.domain.ScenarioRun;
import kz.janapost.scenariorunner.domain.ScenarioRunStatus;

import java.time.Instant;

public record ScenarioRunSummary(
        String id,
        String scenarioId,
        String scenarioName,
        ScenarioRunStatus status,
        RunOutcome executionOutcome,
        RunOutcome validationOutcome,
        Instant startedAt,
        Instant completedAt,
        long durationMs,
        int totalSteps,
        int activeSteps,
        int executedSteps,
        int skippedSteps,
        int passedRules,
        int totalRules) {

    public static ScenarioRunSummary from(ScenarioRun run) {
        return new ScenarioRunSummary(
                run.getId(), run.getScenarioId(), run.getScenarioName(), run.getStatus(),
                run.getExecutionOutcome(), run.getValidationOutcome(), run.getStartedAt(),
                run.getCompletedAt(), run.getDurationMs(), run.getTotalSteps(), run.getActiveSteps(),
                run.getExecutedSteps(), run.getSkippedSteps(), run.getPassedRules(), run.getTotalRules());
    }
}
