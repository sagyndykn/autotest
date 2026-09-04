package kz.janapost.scenariorunner.dto;

import lombok.Builder;
import lombok.Value;

/**
 * What the API returns after running a step: the raw result of the call,
 * and — kept as a separate object rather than merged in — whether that
 * result satisfied the step's validation rules.
 */
@Value
@Builder
public class ExecutionReport {

    String stepId;
    String stepName;
    StepResult result;
    ValidationOutcome validation;
}
