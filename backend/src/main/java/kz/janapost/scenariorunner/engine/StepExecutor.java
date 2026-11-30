package kz.janapost.scenariorunner.engine;

import kz.janapost.scenariorunner.domain.Step;
import kz.janapost.scenariorunner.domain.StepType;
import kz.janapost.scenariorunner.dto.StepResult;

public interface StepExecutor {

    boolean supports(StepType type);

    StepResult execute(Step step);
}
