package kz.janapost.scenariorunner.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ExecutionReport {

    String stepId;
    String stepName;
    StepResult result;
    ValidationOutcome validation;
}
