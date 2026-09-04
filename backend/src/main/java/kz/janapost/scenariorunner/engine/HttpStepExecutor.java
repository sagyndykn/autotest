package kz.janapost.scenariorunner.engine;

import kz.janapost.scenariorunner.domain.HttpRequestSpec;
import kz.janapost.scenariorunner.domain.Step;
import kz.janapost.scenariorunner.domain.StepType;
import kz.janapost.scenariorunner.dto.StepResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Executes an HTTP_REQUEST step: sends the call described by {@link HttpRequestSpec}
 * and folds whatever comes back — success or failure — into a {@link StepResult}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HttpStepExecutor implements StepExecutor {

    private final RestTemplate restTemplate;

    @Override
    public boolean supports(StepType type) {
        return type == StepType.HTTP_REQUEST;
    }

    @Override
    public StepResult execute(Step step) {
        HttpRequestSpec spec = step.getRequest();
        long start = System.currentTimeMillis();

        if (spec == null || spec.getUrl() == null || spec.getUrl().isBlank()) {
            return StepResult.failure("Step has no request URL configured", elapsed(start));
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            if (spec.getHeaders() != null) {
                spec.getHeaders().forEach(headers::set);
            }
            HttpEntity<Object> entity = new HttpEntity<>(spec.getBody(), headers);
            HttpMethod method = HttpMethod.valueOf(spec.getMethod().toUpperCase());

            ResponseEntity<Object> response =
                    restTemplate.exchange(spec.getUrl(), method, entity, Object.class);

            return StepResult.builder()
                    .executed(true)
                    .statusCode(response.getStatusCode().value())
                    .headers(toSingleValueMap(response.getHeaders()))
                    .body(response.getBody())
                    .durationMs(elapsed(start))
                    .build();

        } catch (RestClientException e) {
            log.warn("Step '{}' failed: {}", step.getName(), e.getMessage());
            return StepResult.failure(e.getMessage(), elapsed(start));
        }
    }

    private Map<String, String> toSingleValueMap(HttpHeaders headers) {
        Map<String, String> result = new LinkedHashMap<>();
        headers.forEach((name, values) -> result.put(name, values.isEmpty() ? "" : values.get(0)));
        return result;
    }

    private long elapsed(long startMillis) {
        return System.currentTimeMillis() - startMillis;
    }
}
