package kz.janapost.scenariorunner.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "integrations")
public class Integration {

    @Id
    private String id;

    private String name;
    private String baseUrl;
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
    private String secret;
    @com.fasterxml.jackson.annotation.JsonIgnore
    private java.util.List<FieldMapping> mappingEntries = new java.util.ArrayList<>();

    @org.springframework.data.annotation.Transient
    public java.util.Map<String, String> getFieldMappings() {
        var mappings = new java.util.LinkedHashMap<String, String>();
        if (mappingEntries != null) mappingEntries.forEach(entry -> mappings.put(entry.source(), entry.destination()));
        return mappings;
    }

    public void setFieldMappings(java.util.Map<String, String> mappings) {
        mappingEntries = new java.util.ArrayList<>();
        if (mappings != null) mappings.forEach((source, destination) -> mappingEntries.add(new FieldMapping(source, destination)));
    }

    public record FieldMapping(String source, String destination) {}

    private Instant verifiedAt;

    private Instant createdAt;
    private Instant updatedAt;
}
