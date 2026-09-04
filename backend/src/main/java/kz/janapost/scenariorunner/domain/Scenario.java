package kz.janapost.scenariorunner.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * A named, reusable test scenario. Its steps are stored separately (see {@link Step})
 * and looked up by scenarioId, so a scenario itself stays a lightweight, fast-to-list record.
 */
@Data
@Document(collection = "scenarios")
public class Scenario {

    @Id
    private String id;

    @NotBlank(message = "Scenario name is required")
    @Size(max = 120, message = "Scenario name must be at most 120 characters")
    private String name;
    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    private Instant createdAt;
    private Instant updatedAt;
}
