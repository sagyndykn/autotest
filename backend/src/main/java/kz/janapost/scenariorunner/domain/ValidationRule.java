package kz.janapost.scenariorunner.domain;

import lombok.Data;

@Data
public class ValidationRule {

    private String name;
    private String field;
    private ValidationOperator operator;
    private Object expectedValue;
}
