package kz.janapost.scenariorunner.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import kz.janapost.scenariorunner.domain.HttpRequestSpec;
import kz.janapost.scenariorunner.domain.Integration;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class IntegrationRequestResolverTest {
    private final IntegrationService integrations = mock(IntegrationService.class);
    private final IntegrationRequestResolver resolver = new IntegrationRequestResolver(integrations, new PayloadAdapter(new ObjectMapper()), new MerchantRequestSigner(new ObjectMapper()));

    @Test void resolvesAndAdaptsWithoutMutatingTheStoredRequest() {
        var integration = new Integration();
        integration.setBaseUrl("http://example.test/api");
        integration.setFieldMappings(Map.of("mailNo", "tracking_number"));
        when(integrations.findById("one")).thenReturn(integration);
        var request = new HttpRequestSpec();
        request.setIntegrationId("one");
        request.setUrl("/orders?mode=test");
        request.setBody(Map.of("mailNo", "JP123"));
        var resolved = resolver.resolve(request);
        assertThat(resolved.getUrl()).isEqualTo("http://example.test/api/orders?mode=test");
        assertThat(resolved.getBody()).isEqualTo(Map.of("tracking_number", "JP123"));
        assertThat(request.getUrl()).isEqualTo("/orders?mode=test");
        assertThat(request.getBody()).isEqualTo(Map.of("mailNo", "JP123"));
    }

    @Test void keepsDirectRequestsCompatible() {
        var request = new HttpRequestSpec();
        request.setUrl("http://example.test");
        assertThat(resolver.resolve(request)).isSameAs(request);
        verifyNoInteractions(integrations);
    }

    @Test void rejectsAbsoluteAndProtocolRelativePaths() {
        when(integrations.findById("one")).thenReturn(new Integration());
        for (String url : new String[]{"http://other.test", "//other.test", "orders"}) {
            var request = new HttpRequestSpec();
            request.setIntegrationId("one");
            request.setUrl(url);
            assertThatThrownBy(() -> resolver.resolve(request)).isInstanceOf(IllegalArgumentException.class);
        }
    }
}
