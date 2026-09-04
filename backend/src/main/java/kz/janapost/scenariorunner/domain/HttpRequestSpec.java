package kz.janapost.scenariorunner.domain;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The outbound call a HTTP_REQUEST step makes. Kept as a plain, storable value
 * object so a step's definition is just data, not code.
 */
@Data
public class HttpRequestSpec {

    private String method = "GET";
    private String url;
    private String integrationId;
    private Map<String, String> headers = new LinkedHashMap<>();
    private Object body;
}
