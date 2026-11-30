package kz.janapost.scenariorunner.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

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
