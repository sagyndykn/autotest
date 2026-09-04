package kz.janapost.scenariorunner.engine;

import kz.janapost.scenariorunner.dto.StepResult;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pulls a single value out of a {@link StepResult} by a dotted/bracketed path, so
 * {@link ResultValidator} never needs to know the shape of any particular response.
 * <p>
 * Supported paths:
 * <ul>
 *   <li>{@code status} — the HTTP status code</li>
 *   <li>{@code headers.<name>} — a response header, matched case-insensitively</li>
 *   <li>{@code body} — the whole response body</li>
 *   <li>{@code body.a.b[0].c} — a path into the (already JSON-decoded) response body</li>
 * </ul>
 */
@Component
public class FieldExtractor {

    private static final Pattern SEGMENT = Pattern.compile("\\[(\\d+)]|\\.?([^.\\[]+)");

    public Object extract(StepResult result, String field) {
        if (field == null || field.isBlank()) {
            return null;
        }
        if (field.equals("status")) {
            return result.getStatusCode();
        }
        if (field.startsWith("headers.")) {
            return extractHeader(result, field.substring("headers.".length()));
        }
        if (field.equals("body")) {
            return result.getBody();
        }
        if (field.startsWith("body.") || field.startsWith("body[")) {
            return walk(result.getBody(), field.substring("body".length()));
        }
        return null;
    }

    private Object extractHeader(StepResult result, String name) {
        Map<String, String> headers = result.getHeaders();
        if (headers == null) {
            return null;
        }
        return headers.entrySet().stream()
                .filter(e -> e.getKey().equalsIgnoreCase(name))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    private Object walk(Object current, String remainingPath) {
        Matcher matcher = SEGMENT.matcher(remainingPath);
        while (matcher.find() && current != null) {
            if (matcher.group(1) != null) {
                current = indexInto(current, Integer.parseInt(matcher.group(1)));
            } else {
                current = keyInto(current, matcher.group(2));
            }
        }
        return current;
    }

    private Object keyInto(Object current, String key) {
        if (current instanceof Map<?, ?> map) {
            return map.get(key);
        }
        return null;
    }

    private Object indexInto(Object current, int index) {
        if (current instanceof List<?> list) {
            return index >= 0 && index < list.size() ? list.get(index) : null;
        }
        return null;
    }
}
