package kz.janapost.scenariorunner.service;

import kz.janapost.scenariorunner.service.orders.*;
import kz.janapost.scenariorunner.domain.*;
import kz.janapost.scenariorunner.domain.orders.TestOrder;
import kz.janapost.scenariorunner.engine.HttpStepExecutor;
import kz.janapost.scenariorunner.config.PassthroughResponseErrorHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.client.RestTemplate;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.time.Instant;
import java.math.BigDecimal;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class TestOrderServiceTest {
    private final IntegrationService integrations = mock(IntegrationService.class);
    private final ObjectMapper mapper = new ObjectMapper();
    private final RestTemplate http = new RestTemplate();
    private final MockRestServiceServer server = MockRestServiceServer.createServer(http);
    private final TestOrderService service;
    TestOrderServiceTest() {
        http.setErrorHandler(new PassthroughResponseErrorHandler());
        service=new TestOrderService(integrations,new OrderPayloadAdapter(),new MerchantRequestSigner(mapper),new HttpStepExecutor(http),"http://test.local/ali","http://test.local/temu");
    }
    @Test void generatesUniqueIdsAndValidDrafts() {
        var a=service.generate(); var b=service.generate();
        assertThat(a.mailNo()).isNotEqualTo(b.mailNo());
        try(var factory=jakarta.validation.Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(a)).isEmpty();
        }
    }
    @Test void temuConvertsWeightAndItemsAndSendsCorrectEndpoint() {
        var order=service.generate();
        server.expect(requestTo("http://test.local/temu"))
            .andExpect(method(org.springframework.http.HttpMethod.POST))
            .andExpect(jsonPath("$.logisticsCode").value(order.mailNo()))
            .andExpect(jsonPath("$.packageInfo.weight").value(400))
            .andExpect(jsonPath("$.items[0].exportCurrency").value("KZT"))
            .andRespond(withSuccess("{\"accepted\":true}",MediaType.APPLICATION_JSON));
        var response=service.send(new TestOrderService.OrderRequest("TEMU",order));
        assertThat(response.response().isExecuted()).isTrue();
        assertThat(response.response().getStatusCode()).isEqualTo(200);
        server.verify();
    }
    @Test void aliPreservesOrderIdentityAndLegacyEnvelope() {
        var order=service.generate();
        var payload=mapper.valueToTree(service.preview(new TestOrderService.OrderRequest("ALI1688",order)).payload());
        assertThat(payload.path("mailNo").asText()).isEqualTo(order.mailNo());
        assertThat(payload.at("/create/logisticsOrderCode").asText()).isEqualTo(order.mailNo());
        assertThat(payload.path("tradeOrderId").isIntegralNumber()).isTrue();
        assertThat(payload.at("/create/orderEntries/0/buyAmout").asText()).isEqualTo("1");
    }
    @Test void registeredMerchantUsesUniversalPayloadAndSignature() {
        var integration=new Integration(); integration.setId("one"); integration.setName("xport");
        integration.setSecret("test-secret"); integration.setBaseUrl("http://test.local/merchant"); integration.setVerifiedAt(Instant.now());
        when(integrations.findById("one")).thenReturn(integration);
        var order=service.generate();
        server.expect(requestTo("http://test.local/merchant"))
            .andExpect(header("X-RequestClientID","xport"))
            .andExpect(request -> {
                String timestamp=request.getHeaders().getFirst("X-RequestTimestamp");
                var payload=service.preview(new TestOrderService.OrderRequest("integration:one",order)).payload();
                String expected=new MerchantRequestSigner(mapper).headers("xport","test-secret",payload,Long.parseLong(timestamp)).get("X-RequestClientSign");
                assertThat(request.getHeaders().getFirst("X-RequestClientSign")).isEqualTo(expected);
            })
            .andExpect(jsonPath("$.params.orderInfo.mailNo").value(order.mailNo()))
            .andExpect(jsonPath("$.params.clientInfo.street").value("Test street"))
            .andRespond(withSuccess("{\"ok\":true}",MediaType.APPLICATION_JSON));
        assertThat(service.send(new TestOrderService.OrderRequest("integration:one",order)).response().getStatusCode()).isEqualTo(200);
        server.verify();
    }
    @Test void unverifiedIntegrationCannotSend() {
        var integration=new Integration(); when(integrations.findById("one")).thenReturn(integration);
        assertThatThrownBy(() -> service.send(new TestOrderService.OrderRequest("integration:one",service.generate())))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Re-register");
        server.verify();
    }
    @Test void providerErrorsAreReturnedWithoutClaimingSuccess() {
        server.expect(requestTo("http://test.local/ali")).andRespond(withStatus(org.springframework.http.HttpStatus.BAD_REQUEST).body("{\"error\":\"invalid station\"}").contentType(MediaType.APPLICATION_JSON));
        var result=service.send(new TestOrderService.OrderRequest("ALI1688",service.generate())).response();
        assertThat(result.isExecuted()).isTrue();
        assertThat(result.getStatusCode()).isEqualTo(400);
        assertThat(mapper.valueToTree(result.getBody()).path("error").asText()).isEqualTo("invalid station");
        server.verify();
    }
    @Test void doorDeliveryDoesNotSendTemuStation() {
        var o=service.generate();
        var door=new TestOrder(o.mailNo(),o.orderId(),o.timestamp(),o.buyer(),o.address(),TestOrder.DeliveryType.DOOR,o.transportMethod(),null,new BigDecimal("1.25"),o.items());
        var payload=mapper.valueToTree(service.preview(new TestOrderService.OrderRequest("TEMU",door)).payload());
        assertThat(payload.has("stationCode")).isFalse();
        assertThat(payload.at("/packageInfo/weight").asInt()).isEqualTo(1250);
    }
}
