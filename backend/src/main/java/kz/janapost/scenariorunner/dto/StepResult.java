package kz.janapost.scenariorunner.dto;

import lombok.Builder;
import lombok.Value;

import java.util.Map;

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
