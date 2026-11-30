package kz.janapost.scenariorunner.service;

import kz.janapost.scenariorunner.domain.Step;
import kz.janapost.scenariorunner.dto.ExecutionReport;
import kz.janapost.scenariorunner.dto.StepResult;
import kz.janapost.scenariorunner.dto.ValidationOutcome;
import kz.janapost.scenariorunner.engine.ResultValidator;
import kz.janapost.scenariorunner.engine.StepExecutor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExecutionService {

    private final StepService stepService;
    private final List<StepExecutor> stepExecutors;
    private final ResultValidator resultValidator;
    private final IntegrationRequestResolver requestResolver;

    public ExecutionReport run(String stepId) {
        Step step = stepService.findById(stepId);

        StepResult result;
        try {
            Step executable = new Step();
            org.springframework.beans.BeanUtils.copyProperties(step, executable);
            executable.setRequest(requestResolver.resolve(step.getRequest()));
            result = findExecutor(executable)
                .map(executor -> executor.execute(executable))
                .orElseGet(() -> StepResult.failure(
                        "No executor registered for step type " + step.getType(), 0));
        } catch (IllegalArgumentException | kz.janapost.scenariorunner.exception.NotFoundException ex) {
            result = StepResult.failure(ex.getMessage(), 0);
        }

        ValidationOutcome validation = result.isExecuted()
                ? resultValidator.validate(result, step.getValidationRules())
                : ValidationOutcome.empty();

        return ExecutionReport.builder()
                .stepId(step.getId())
                .stepName(step.getName())
                .result(result)
                .validation(validation)
                .build();
    }

    private Optional<StepExecutor> findExecutor(Step step) {
        return stepExecutors.stream()
                .filter(executor -> executor.supports(step.getType()))
                .findFirst();
    }
}
