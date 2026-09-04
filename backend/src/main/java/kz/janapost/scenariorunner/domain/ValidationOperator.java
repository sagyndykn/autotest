package kz.janapost.scenariorunner.domain;

/**
 * The comparison a validation rule applies between the actual and the expected value.
 */
public enum ValidationOperator {
    EQUALS,
    NOT_EQUALS,
    CONTAINS,
    GREATER_THAN,
    LESS_THAN,
    MATCHES,
    NOT_EMPTY
}
