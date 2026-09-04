package kz.janapost.scenariorunner.service;

import kz.janapost.scenariorunner.domain.Step;
import kz.janapost.scenariorunner.domain.StepType;
import kz.janapost.scenariorunner.dto.ExecutionReport;
import kz.janapost.scenariorunner.dto.StepResult;
import kz.janapost.scenariorunner.dto.ValidationOutcome;
import kz.janapost.scenariorunner.engine.ResultValidator;
import kz.janapost.scenariorunner.engine.StepExecutor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExecutionServiceTest {

    @Mock
    private StepService stepService;

    @Mock
    private StepExecutor httpExecutor;

    @Mock
    private ResultValidator resultValidator;

    @Mock
    private IntegrationRequestResolver requestResolver;

    @Test
    void picksTheExecutorThatSupportsTheStepsType() {
        Step step = new Step();
        step.setId("step-1");
        step.setName("Create order");
        step.setType(StepType.HTTP_REQUEST);

        StepResult executedResult = StepResult.builder().executed(true).statusCode(200).build();
        ValidationOutcome passingOutcome = ValidationOutcome.builder()
                .passed(true).passedCount(0).totalCount(0).ruleOutcomes(List.of()).build();

        when(stepService.findById("step-1")).thenReturn(step);
        when(httpExecutor.supports(StepType.HTTP_REQUEST)).thenReturn(true);
        when(httpExecutor.execute(org.mockito.ArgumentMatchers.any(Step.class))).thenReturn(executedResult);
        when(resultValidator.validate(executedResult, step.getValidationRules())).thenReturn(passingOutcome);

        ExecutionService executionService =
                new ExecutionService(stepService, List.of(httpExecutor), resultValidator, requestResolver);

        ExecutionReport report = executionService.run("step-1");

        assertThat(report.getResult().isExecuted()).isTrue();
        assertThat(report.getValidation().isPassed()).isTrue();
    }

    @Test
    void reportsAClearFailureWhenNoExecutorSupportsTheStepType() {
        Step step = new Step();
        step.setId("step-2");
        step.setName("Unsupported step");
        step.setType(StepType.HTTP_REQUEST);

        when(stepService.findById("step-2")).thenReturn(step);
        when(httpExecutor.supports(StepType.HTTP_REQUEST)).thenReturn(false);

        ExecutionService executionService =
                new ExecutionService(stepService, List.of(httpExecutor), resultValidator, requestResolver);

        ExecutionReport report = executionService.run("step-2");

        assertThat(report.getResult().isExecuted()).isFalse();
        assertThat(report.getResult().getError()).contains("No executor registered");
        assertThat(report.getValidation().isPassed()).isTrue();
        assertThat(report.getValidation().getTotalCount()).isZero();
    }
}
