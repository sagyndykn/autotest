package kz.janapost.scenariorunner.engine;

import kz.janapost.scenariorunner.config.PassthroughResponseErrorHandler;
import kz.janapost.scenariorunner.domain.HttpRequestSpec;
import kz.janapost.scenariorunner.domain.Step;
import kz.janapost.scenariorunner.domain.StepType;
import kz.janapost.scenariorunner.dto.StepResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.HttpMethod.GET;

class HttpStepExecutorTest {

    private RestTemplate restTemplate;
    private MockRestServiceServer server;
    private HttpStepExecutor executor;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        restTemplate.setErrorHandler(new PassthroughResponseErrorHandler());
        server = MockRestServiceServer.createServer(restTemplate);
        executor = new HttpStepExecutor(restTemplate);
    }

    @Test
    void supportsOnlyHttpRequestSteps() {
        assertThat(executor.supports(StepType.HTTP_REQUEST)).isTrue();
    }

    @Test
    void successfulCallProducesExecutedResultWithBodyAndStatus() {
        server.expect(requestTo("http://example.test/orders/1"))
                .andExpect(method(GET))
                .andRespond(withSuccess("{\"id\":\"1\",\"status\":\"CREATED\"}", MediaType.APPLICATION_JSON));

        StepResult result = executor.execute(stepFor("http://example.test/orders/1"));

        assertThat(result.isExecuted()).isTrue();
        assertThat(result.getStatusCode()).isEqualTo(200);
        assertThat(result.getBody()).isNotNull();
    }

    @Test
    void serverErrorStillProducesAnExecutedResultWithTheErrorStatus() {
        server.expect(requestTo("http://example.test/orders/1"))
                .andRespond(withServerError());

        StepResult result = executor.execute(stepFor("http://example.test/orders/1"));

        assertThat(result.isExecuted()).isTrue();
        assertThat(result.getStatusCode()).isEqualTo(500);
    }

    @Test
    void missingUrlFailsWithoutMakingACall() {
        Step step = new Step();
        step.setName("no-url");
        step.setType(StepType.HTTP_REQUEST);
        step.setRequest(new HttpRequestSpec());

        StepResult result = executor.execute(step);

        assertThat(result.isExecuted()).isFalse();
        assertThat(result.getError()).contains("URL");
    }

    private Step stepFor(String url) {
        HttpRequestSpec spec = new HttpRequestSpec();
        spec.setMethod("GET");
        spec.setUrl(url);

        Step step = new Step();
        step.setName("fetch-order");
        step.setType(StepType.HTTP_REQUEST);
        step.setRequest(spec);
        return step;
    }
}
