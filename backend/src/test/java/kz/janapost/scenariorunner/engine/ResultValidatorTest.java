package kz.janapost.scenariorunner.engine;

import kz.janapost.scenariorunner.domain.ValidationOperator;
import kz.janapost.scenariorunner.domain.ValidationRule;
import kz.janapost.scenariorunner.dto.StepResult;
import kz.janapost.scenariorunner.dto.ValidationOutcome;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ResultValidatorTest {

    private final ResultValidator validator = new ResultValidator(new FieldExtractor());

    @Test
    void noRulesMeansAutomaticPass() {
        StepResult result = StepResult.builder().executed(true).statusCode(200).build();

        ValidationOutcome outcome = validator.validate(result, List.of());

        assertThat(outcome.isPassed()).isTrue();
        assertThat(outcome.getTotalCount()).isZero();
    }

    @Test
    void statusEqualsRulePasses() {
        StepResult result = StepResult.builder().executed(true).statusCode(200).build();
        ValidationRule rule = rule("status", ValidationOperator.EQUALS, 200);

        ValidationOutcome outcome = validator.validate(result, List.of(rule));

        assertThat(outcome.isPassed()).isTrue();
        assertThat(outcome.getPassedCount()).isEqualTo(1);
    }

    @Test
    void statusEqualsRuleFailsAndReportsActualValue() {
        StepResult result = StepResult.builder().executed(true).statusCode(500).build();
        ValidationRule rule = rule("status", ValidationOperator.EQUALS, 200);

        ValidationOutcome outcome = validator.validate(result, List.of(rule));

        assertThat(outcome.isPassed()).isFalse();
        assertThat(outcome.getRuleOutcomes()).hasSize(1);
        assertThat(outcome.getRuleOutcomes().get(0).getActualValue()).isEqualTo(500);
    }

    @Test
    void bodyPathIsResolvedThroughNestedMapsAndLists() {
        StepResult result = StepResult.builder()
                .executed(true)
                .statusCode(200)
                .body(Map.of("data", List.of(Map.of("id", "abc-123"))))
                .build();
        ValidationRule rule = rule("body.data[0].id", ValidationOperator.EQUALS, "abc-123");

        ValidationOutcome outcome = validator.validate(result, List.of(rule));

        assertThat(outcome.isPassed()).isTrue();
    }

    @Test
    void containsOperatorMatchesSubstring() {
        StepResult result = StepResult.builder().executed(true).body("order created successfully").build();
        ValidationRule rule = rule("body", ValidationOperator.CONTAINS, "created");

        assertThat(validator.validate(result, List.of(rule)).isPassed()).isTrue();
    }

    @Test
    void greaterThanOperatorComparesNumerically() {
        StepResult result = StepResult.builder().executed(true).body(Map.of("total", 42)).build();
        ValidationRule rule = rule("body.total", ValidationOperator.GREATER_THAN, 10);

        assertThat(validator.validate(result, List.of(rule)).isPassed()).isTrue();
    }

    @Test
    void stepFailsOverallIfAnySingleRuleFails() {
        StepResult result = StepResult.builder().executed(true).statusCode(200).body(Map.of("id", "x")).build();
        ValidationRule passingRule = rule("status", ValidationOperator.EQUALS, 200);
        ValidationRule failingRule = rule("body.id", ValidationOperator.EQUALS, "y");

        ValidationOutcome outcome = validator.validate(result, List.of(passingRule, failingRule));

        assertThat(outcome.isPassed()).isFalse();
        assertThat(outcome.getPassedCount()).isEqualTo(1);
        assertThat(outcome.getTotalCount()).isEqualTo(2);
    }

    private ValidationRule rule(String field, ValidationOperator operator, Object expected) {
        ValidationRule rule = new ValidationRule();
        rule.setName("rule-" + field);
        rule.setField(field);
        rule.setOperator(operator);
        rule.setExpectedValue(expected);
        return rule;
    }
}
