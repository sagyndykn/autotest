package kz.janapost.scenariorunner.domain;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
public class HttpRequestSpec {

    private String method = "GET";
    private String url;
    private String integrationId;
    private Map<String, String> headers = new LinkedHashMap<>();
    private Object body;
}
