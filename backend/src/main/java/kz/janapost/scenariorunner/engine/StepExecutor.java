package kz.janapost.scenariorunner.engine;

import kz.janapost.scenariorunner.domain.Step;
import kz.janapost.scenariorunner.domain.StepType;
import kz.janapost.scenariorunner.dto.StepResult;

/**
 * Carries out one {@link Step} and returns a normalized {@link StepResult}.
 * <p>
 * Each {@link StepType} gets its own implementation, picked at runtime by
 * {@link #supports(StepType)} — adding a new step type later means adding a new
 * implementation of this interface, not touching the ones that already exist.
 */
public interface StepExecutor {

    boolean supports(StepType type);

    StepResult execute(Step step);
}
