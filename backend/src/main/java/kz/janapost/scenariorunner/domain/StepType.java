package kz.janapost.scenariorunner.domain;

/**
 * What kind of action a step performs. Only HTTP_REQUEST is executable today;
 * the engine (see StepExecutor) is written so a new kind is a new implementation,
 * not a change to existing ones.
 */
public enum StepType {
    HTTP_REQUEST
}
