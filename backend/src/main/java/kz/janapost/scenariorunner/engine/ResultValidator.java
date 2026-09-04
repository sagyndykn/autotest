package kz.janapost.scenariorunner.engine;

import kz.janapost.scenariorunner.domain.ValidationOperator;
import kz.janapost.scenariorunner.domain.ValidationRule;
import kz.janapost.scenariorunner.dto.RuleOutcome;
import kz.janapost.scenariorunner.dto.StepResult;
import kz.janapost.scenariorunner.dto.ValidationOutcome;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Judges a {@link StepResult} against a list of {@link ValidationRule}s. This is the
 * one place that knows how to compare values — every step type produces the same
 * {@link StepResult} shape, so the same validator works for all of them.
 * <p>
 * A step passes only if every rule attached to it passes.
 */
@Component
@RequiredArgsConstructor
public class ResultValidator {

    private final FieldExtractor fieldExtractor;

    public ValidationOutcome validate(StepResult result, List<ValidationRule> rules) {
        if (rules == null || rules.isEmpty()) {
            return ValidationOutcome.empty();
        }

        List<RuleOutcome> outcomes = new ArrayList<>();
        for (ValidationRule rule : rules) {
            outcomes.add(evaluate(result, rule));
        }

        long passedCount = outcomes.stream().filter(RuleOutcome::isPassed).count();

        return ValidationOutcome.builder()
                .passed(passedCount == outcomes.size())
                .passedCount((int) passedCount)
                .totalCount(outcomes.size())
                .ruleOutcomes(outcomes)
                .build();
    }

    private RuleOutcome evaluate(StepResult result, ValidationRule rule) {
        Object actual = fieldExtractor.extract(result, rule.getField());
        boolean passed = compare(rule.getOperator(), actual, rule.getExpectedValue());

        return RuleOutcome.builder()
                .ruleName(rule.getName())
                .field(rule.getField())
                .passed(passed)
                .actualValue(actual)
                .expectedValue(rule.getExpectedValue())
                .message(passed
                        ? "OK"
                        : "Expected %s %s but got %s".formatted(rule.getOperator(), rule.getExpectedValue(), actual))
                .build();
    }

    private boolean compare(ValidationOperator operator, Object actual, Object expected) {
        if (operator == null) {
            return false;
        }
        return switch (operator) {
            case EQUALS -> equalsLoosely(actual, expected);
            case NOT_EQUALS -> !equalsLoosely(actual, expected);
            case CONTAINS -> actual != null && expected != null && actual.toString().contains(expected.toString());
            case GREATER_THAN -> compareNumbers(actual, expected) > 0;
            case LESS_THAN -> compareNumbers(actual, expected) < 0;
            case MATCHES -> actual != null && expected != null
                    && Pattern.compile(expected.toString()).matcher(actual.toString()).find();
            case NOT_EMPTY -> actual != null && !actual.toString().isBlank();
        };
    }

    private boolean equalsLoosely(Object actual, Object expected) {
        if (actual == null || expected == null) {
            return actual == expected;
        }
        if (isNumeric(actual) && isNumeric(expected)) {
            return toDouble(actual) == toDouble(expected);
        }
        return actual.toString().equals(expected.toString());
    }

    private double compareNumbers(Object actual, Object expected) {
        return toDouble(actual) - toDouble(expected);
    }

    private boolean isNumeric(Object value) {
        if (value instanceof Number) {
            return true;
        }
        try {
            Double.parseDouble(value.toString());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private double toDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }
}
