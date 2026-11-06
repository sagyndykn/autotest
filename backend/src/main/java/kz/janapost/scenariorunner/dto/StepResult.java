package kz.janapost.scenariorunner.dto;

import lombok.Builder;
import lombok.Value;

import java.util.Map;

/**
 * The normalized outcome of actually running a step, independent of what kind
 * of step produced it. This is the one shape {@link kz.janapost.scenariorunner.engine.ResultValidator}
 * has to understand, no matter how many step types the engine grows to support.
 */
@Value
@Builder
public class StepResult {

    boolean executed;
    String error;

    Integer statusCode;
    Map<String, String> headers;
    Object body;
    long durationMs;

    public static StepResult failure(String error, long durationMs) {
        return StepResult.builder()
                .executed(false)
                .error(error)
                .durationMs(durationMs)
                .build();
    }
}
