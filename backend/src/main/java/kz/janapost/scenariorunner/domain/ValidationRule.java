package kz.janapost.scenariorunner.domain;

import lombok.Data;

/**
 * One assertion to run against a step's result.
 * <p>
 * {@code field} selects what to check: "status" for the HTTP status code,
 * "headers.&lt;name&gt;" for a response header, or "body.a.b[0].c" for a path into
 * the response body (see {@link kz.janapost.scenariorunner.engine.FieldExtractor}).
 */
@Data
public class ValidationRule {

    private String name;
    private String field;
    private ValidationOperator operator;
    private Object expectedValue;
}
