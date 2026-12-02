package kz.janapost.autotest.engine;

import kz.janapost.autotest.domain.Step;
import kz.janapost.autotest.domain.StepType;
import kz.janapost.autotest.dto.StepResult;

public interface StepExecutor {

    boolean supports(StepType type);

    StepResult execute(Step step);
}
