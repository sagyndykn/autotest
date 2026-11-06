package kz.janapost.scenariorunner.service;

import kz.janapost.scenariorunner.domain.RunOutcome;
import kz.janapost.scenariorunner.domain.Scenario;
import kz.janapost.scenariorunner.domain.ScenarioRun;
import kz.janapost.scenariorunner.domain.ScenarioRunStatus;
import kz.janapost.scenariorunner.domain.ScenarioRunStep;
import kz.janapost.scenariorunner.domain.Step;
import kz.janapost.scenariorunner.dto.ExecutionReport;
import kz.janapost.scenariorunner.dto.ScenarioRunSummary;
import kz.janapost.scenariorunner.dto.StepResult;
import kz.janapost.scenariorunner.dto.ValidationOutcome;
import kz.janapost.scenariorunner.exception.NotFoundException;
import kz.janapost.scenariorunner.repository.ScenarioRunRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScenarioRunService {

    private final ScenarioRunRepository scenarioRunRepository;
    private final ScenarioService scenarioService;
    private final StepService stepService;
    private final ExecutionService executionService;

    public ScenarioRun run(String scenarioId) {
        Scenario scenario = scenarioService.findById(scenarioId);
        List<Step> steps = stepService.findByScenario(scenarioId);
        int activeSteps = (int) steps.stream().filter(Step::isActive).count();
        if (activeSteps == 0) {
            throw new IllegalArgumentException("Add at least one active step before running this scenario.");
        }

        Instant startedAt = Instant.now();
        ScenarioRun run = new ScenarioRun();
        run.setScenarioId(scenario.getId());
        run.setScenarioName(scenario.getName());
        run.setStatus(ScenarioRunStatus.RUNNING);
        run.setExecutionOutcome(RunOutcome.NOT_RUN);
        run.setValidationOutcome(RunOutcome.NOT_RUN);
        run.setStartedAt(startedAt);
        run.setTotalSteps(steps.size());
        run.setActiveSteps(activeSteps);
        run.setSteps(new ArrayList<>());
        run = scenarioRunRepository.save(run);

        boolean executionFailed = false;
        boolean validationFailed = false;
        boolean stoppedAfterExecutionFailure = false;

        for (Step step : steps) {
            if (!step.isActive()) {
                run.getSteps().add(runStep(step, false, RunOutcome.SKIPPED, RunOutcome.NOT_RUN, null));
                run.setSkippedSteps(run.getSkippedSteps() + 1);
                continue;
            }

            if (stoppedAfterExecutionFailure) {
                run.getSteps().add(runStep(step, true, RunOutcome.SKIPPED, RunOutcome.NOT_RUN, null));
                run.setSkippedSteps(run.getSkippedSteps() + 1);
                continue;
            }

            ExecutionReport report = executeSafely(step);
            boolean executed = report.getResult() != null && report.getResult().isExecuted();
            RunOutcome executionOutcome = executed ? RunOutcome.PASSED : RunOutcome.FAILED;
            RunOutcome validationOutcome = RunOutcome.NOT_RUN;

            if (!executed) {
                executionFailed = true;
                stoppedAfterExecutionFailure = true;
            } else {
                run.setExecutedSteps(run.getExecutedSteps() + 1);
                ValidationOutcome validation = report.getValidation();
                if (validation != null && validation.getTotalCount() > 0) {
                    run.setTotalRules(run.getTotalRules() + validation.getTotalCount());
                    run.setPassedRules(run.getPassedRules() + validation.getPassedCount());
                    validationOutcome = validation.isPassed() ? RunOutcome.PASSED : RunOutcome.FAILED;
                    validationFailed |= !validation.isPassed();
                }
            }

            run.getSteps().add(runStep(step, true, executionOutcome, validationOutcome, report));
        }

        run.setExecutionOutcome(executionFailed ? RunOutcome.FAILED : RunOutcome.PASSED);
        run.setValidationOutcome(run.getTotalRules() == 0
                ? RunOutcome.NOT_RUN
                : validationFailed ? RunOutcome.FAILED : RunOutcome.PASSED);
        run.setStatus(executionFailed || validationFailed ? ScenarioRunStatus.FAILED : ScenarioRunStatus.PASSED);
        run.setCompletedAt(Instant.now());
        run.setDurationMs(Duration.between(startedAt, run.getCompletedAt()).toMillis());
        return scenarioRunRepository.save(run);
    }

    public List<ScenarioRunSummary> findRecent(int requestedLimit) {
        int limit = Math.max(1, Math.min(requestedLimit, 100));
        return scenarioRunRepository.findAllByOrderByStartedAtDesc(PageRequest.of(0, limit))
                .stream().map(ScenarioRunSummary::from).toList();
    }

    public ScenarioRun findById(String runId) {
        return scenarioRunRepository.findById(runId)
                .orElseThrow(() -> new NotFoundException("Scenario run not found: " + runId));
    }

    private ExecutionReport executeSafely(Step step) {
        try {
            return executionService.run(step.getId());
        } catch (RuntimeException ex) {
            return ExecutionReport.builder()
                    .stepId(step.getId())
                    .stepName(step.getName())
                    .result(StepResult.failure("Step could not be executed.", 0))
                    .validation(ValidationOutcome.empty())
                    .build();
        }
    }

    private ScenarioRunStep runStep(Step step, boolean active, RunOutcome execution,
                                    RunOutcome validation, ExecutionReport report) {
        return ScenarioRunStep.builder()
                .stepId(step.getId())
                .stepName(step.getName())
                .orderIndex(step.getOrderIndex())
                .active(active)
                .executionOutcome(execution)
                .validationOutcome(validation)
                .report(report)
                .build();
    }
}
