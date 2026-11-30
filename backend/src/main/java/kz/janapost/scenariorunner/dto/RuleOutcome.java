package kz.janapost.scenariorunner.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RuleOutcome {

    String ruleName;
    String field;
    boolean passed;
    Object actualValue;
    Object expectedValue;
    String message;
}
