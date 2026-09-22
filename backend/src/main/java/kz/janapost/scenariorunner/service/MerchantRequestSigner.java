package kz.janapost.scenariorunner.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Component
@RequiredArgsConstructor
public class MerchantRequestSigner {
    private final ObjectMapper mapper;

    public Map<String, String> headers(String name, String secret, Object body, long timestamp) {
        if (secret == null || secret.isBlank()) throw new IllegalArgumentException("Integration secret is required");
        try {
            Object value = mapper.convertValue(body == null ? Map.of() : body, Object.class);
            String json = mapper.writeValueAsString(sorted(value));
            String data = "X-RequestClientType=ThirdServices&X-RequestClientID=" + name
                    + "&X-RequestTimestamp=" + timestamp + "&data=" + json;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            Map<String, String> headers = new LinkedHashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("X-TokenInfo", mapper.writeValueAsString(Map.of("jpid", name)));
            headers.put("X-RequestClientType", "ThirdServices");
            headers.put("X-RequestClientID", name);
            headers.put("X-RequestTimestamp", Long.toString(timestamp));
            headers.put("X-RequestClientSign", Base64.getEncoder().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8))));
            return headers;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Could not sign Merchant API request");
        }
    }

    private Object sorted(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> result = new TreeMap<>();
            map.forEach((key, item) -> result.put(key.toString(), sorted(item)));
            return result;
        }
        if (value instanceof Iterable<?> items) {
            List<Object> result = new ArrayList<>();
            items.forEach(item -> result.add(sorted(item)));
            return result;
        }
        return value;
    }
}
