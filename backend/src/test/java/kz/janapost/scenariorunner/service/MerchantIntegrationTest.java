package kz.janapost.scenariorunner.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import kz.janapost.scenariorunner.domain.Integration;
import kz.janapost.scenariorunner.repository.IntegrationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.util.*;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class MerchantIntegrationTest {
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
    private final MerchantRequestSigner signer = new MerchantRequestSigner(mapper);

    @Test void signatureMatchesThePreviousProtocolIncludingNestedKeysAndUnicode() throws Exception {
        var payload = Map.of("z", List.of(Map.of("b", 2, "a", "тест")), "a", 1);
        String canonical = "X-RequestClientType=ThirdServices&X-RequestClientID=xport&X-RequestTimestamp=123&data={\"a\":1,\"z\":[{\"a\":\"тест\",\"b\":2}]}";
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        var headers = signer.headers("xport", "secret", payload, 123);
        assertThat(headers.get("X-RequestClientSign")).isEqualTo(Base64.getEncoder().encodeToString(mac.doFinal(canonical.getBytes(StandardCharsets.UTF_8))));
        assertThat(headers.get("X-TokenInfo")).isEqualTo("{\"jpid\":\"xport\"}");
        assertThat(signer.headers("xport", "secret", Map.of("a", 1, "z", List.of(Map.of("a", "тест", "b", 2))), 123)).isEqualTo(headers);
    }

    @Test void signedPingMustSucceedBeforeSavingAndClientControlsCannotOverrideUrl() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/merchant-api/xport/mode1/order/pre_create", exchange -> {
            var request = mapper.readValue(exchange.getRequestBody(), Map.class);
            String timestamp = exchange.getRequestHeaders().getFirst("X-RequestTimestamp");
            String expected = signer.headers("xport", "correct", request, Long.parseLong(timestamp)).get("X-RequestClientSign");
            boolean valid = expected.equals(exchange.getRequestHeaders().getFirst("X-RequestClientSign")) && request.equals(Map.of("ping", "test"));
            byte[] response = (valid ? "{\"ok\":true}" : "{\"error\":\"bad secret\"}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(valid ? 200 : 401, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        try {
            var repository = mock(IntegrationRepository.class);
            when(repository.findAll()).thenReturn(List.of());
            when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
            var merchant = new MerchantApiClient(signer, new RestTemplateBuilder(), "http://127.0.0.1:" + server.getAddress().getPort());
            var service = new IntegrationService(repository, merchant, new PayloadAdapter(mapper));
            var input = new Integration(); input.setName("xport"); input.setSecret("wrong");
            assertThatThrownBy(() -> service.create(input)).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("verification failed");
            verify(repository, never()).save(any());
            input.setSecret("correct"); input.setBaseUrl("http://untrusted.test");
            var saved = service.create(input);
            assertThat(saved.getBaseUrl()).isEqualTo(merchant.endpoint("xport"));
            assertThat(saved.getVerifiedAt()).isNotNull();
            assertThat(mapper.writeValueAsString(saved)).doesNotContain("correct").doesNotContain("secret");
            verify(repository).save(any());
        } finally { server.stop(0); }
    }
}
