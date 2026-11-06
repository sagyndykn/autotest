package kz.janapost.scenariorunner.dto;

import lombok.Builder;
import lombok.Value;

/** The pass/fail verdict for a single {@link kz.janapost.scenariorunner.domain.ValidationRule}. */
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
