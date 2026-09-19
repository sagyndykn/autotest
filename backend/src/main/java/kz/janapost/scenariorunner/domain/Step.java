package kz.janapost.scenariorunner.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * One step within a {@link Scenario}: what to run ({@link #type}, {@link #request})
 * and how to judge whether it succeeded ({@link #validationRules}).
 * <p>
 * Steps belong to a scenario by {@link #scenarioId} rather than being embedded in it,
 * so a scenario with many steps stays cheap to load and steps can be reordered or
 * queried independently.
 */
@Data
@Document(collection = "steps")
public class Step {

    @Id
    private String id;

    @Indexed
    private String scenarioId;

    @NotBlank(message = "Step name is required")
    @Size(max = 120, message = "Step name must be at most 120 characters")
    private String name;
    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;
    private int orderIndex;
    private boolean active = true;

    private StepType type;
    private HttpRequestSpec request;

    private List<ValidationRule> validationRules = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;
}
