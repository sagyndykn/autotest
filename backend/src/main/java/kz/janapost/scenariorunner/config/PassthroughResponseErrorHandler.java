package kz.janapost.scenariorunner.config;

import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResponseErrorHandler;

import java.io.IOException;

/**
 * Tells {@link org.springframework.web.client.RestTemplate} that no HTTP status
 * code is ever an "error". A test step needs to see a 404 or a 500 as a normal,
 * inspectable result — that's what its validation rules are for — so only a real
 * transport failure (timeout, connection refused, unknown host) should ever
 * surface as an exception out of the executor.
 */
public class PassthroughResponseErrorHandler implements ResponseErrorHandler {

    @Override
    public boolean hasError(ClientHttpResponse response) {
        return false;
    }

    @Override
    public void handleError(ClientHttpResponse response) throws IOException {
        // never called: hasError always reports no error
    }
}
