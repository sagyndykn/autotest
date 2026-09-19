package kz.janapost.scenariorunner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import java.util.Map;

/** Maps source dot paths to destination dot paths; unmapped fields are omitted. */
@Component
@RequiredArgsConstructor
public class PayloadAdapter {
    private final ObjectMapper mapper;

    public void validate(Map<String, String> mappings) {
        if (mappings == null) return;
        for (var entry : mappings.entrySet()) {
            checkPath(entry.getKey());
            checkPath(entry.getValue());
        }
        var targets = mappings.values().stream().toList();
        for (int i = 0; i < targets.size(); i++) {
            for (int j = i + 1; j < targets.size(); j++) {
                String a = targets.get(i), b = targets.get(j);
                if (a.equals(b) || a.startsWith(b + ".") || b.startsWith(a + "."))
                    throw new IllegalArgumentException("Conflicting destination paths: " + a + " and " + b);
            }
        }
    }

    public Object adapt(Object payload, Map<String, String> mappings) {
        validate(mappings);
        if (mappings == null || mappings.isEmpty()) return payload;
        JsonNode source = mapper.valueToTree(payload);
        ObjectNode result = mapper.createObjectNode();
        for (var entry : mappings.entrySet()) {
            JsonNode value = source;
            for (String segment : entry.getKey().split("\\.")) {
                value = value.path(segment);
            }
            if (value.isMissingNode())
                throw new IllegalArgumentException("Missing source field: " + entry.getKey());
            String[] segments = entry.getValue().split("\\.");
            ObjectNode parent = result;
            for (int i = 0; i < segments.length - 1; i++) {
                JsonNode child = parent.get(segments[i]);
                parent = child == null ? parent.putObject(segments[i]) : (ObjectNode) child;
            }
            parent.set(segments[segments.length - 1], value.deepCopy());
        }
        return mapper.convertValue(result, Object.class);
    }

    private void checkPath(String path) {
        if (path == null || !path.matches("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*"))
            throw new IllegalArgumentException("Use dot-separated object field names: " + path);
    }
}
