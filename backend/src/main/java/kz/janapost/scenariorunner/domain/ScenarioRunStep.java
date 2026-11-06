package kz.janapost.scenariorunner.domain;

import kz.janapost.scenariorunner.dto.ExecutionReport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScenarioRunStep {

    private String stepId;
    private String stepName;
    private int orderIndex;
    private boolean active;
    private RunOutcome executionOutcome;
    private RunOutcome validationOutcome;
    private ExecutionReport report;
}
