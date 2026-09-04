package kz.janapost.scenariorunner.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/**
 * The overall verdict for a step's result: every individual rule outcome,
 * plus whether the step passes as a whole (all rules must pass).
 */
@Value
@Builder
public class ValidationOutcome {

    boolean passed;
    int passedCount;
    int totalCount;
    List<RuleOutcome> ruleOutcomes;

    public static ValidationOutcome empty() {
        return ValidationOutcome.builder()
                .passed(true)
                .passedCount(0)
                .totalCount(0)
                .ruleOutcomes(List.of())
                .build();
    }
}
