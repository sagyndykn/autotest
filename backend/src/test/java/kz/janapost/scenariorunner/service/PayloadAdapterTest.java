package kz.janapost.scenariorunner.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

class PayloadAdapterTest {
    private final PayloadAdapter adapter = new PayloadAdapter(new ObjectMapper());

    @Test void mapsNestedFieldsAndPreservesValueTypes() {
        var input = Map.of("mailNo", "JP123", "buyer", Map.of("name", "Test"), "items", List.of(1, 2), "weight", 12);
        assertThat(adapter.adapt(input, Map.of("mailNo", "tracking_number", "buyer.name", "recipient.name", "items", "products", "weight", "mass")))
            .isEqualTo(Map.of("tracking_number", "JP123", "recipient", Map.of("name", "Test"), "products", List.of(1, 2), "mass", 12));
        assertThat(input).containsKey("mailNo");
    }

    @Test void emptyMappingsPreserveThePayload() {
        var input = Map.of("value", 123);
        assertThat(adapter.adapt(input, Map.of())).isSameAs(input);
    }

    @Test void missingSourceIsAnExplicitError() {
        assertThatThrownBy(() -> adapter.adapt(Map.of(), Map.of("buyer.name", "name")))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Missing source field");
    }

    @Test void rejectsOverlappingAndDuplicateDestinations() {
        assertThatThrownBy(() -> adapter.validate(Map.of("a", "buyer", "b", "buyer.name")))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> adapter.validate(Map.of("a", "same", "b", "same")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test void preservesExplicitNull() {
        var input = new java.util.HashMap<String, Object>();
        input.put("value", null);
        var result = (Map<?, ?>) adapter.adapt(input, Map.of("value", "result"));
        assertThat(result.containsKey("result")).isTrue();
        assertThat(result.get("result")).isNull();
    }
}
