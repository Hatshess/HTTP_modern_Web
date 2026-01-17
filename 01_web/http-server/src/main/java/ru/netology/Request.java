package ru.netology;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Request {
    private final String method;
    private final String path;
    private final Map<String, List<String>> queryParams;
    private final Headers headers;
    private final byte[] body;
    private final Map<String, List<String>> formParams;

    public Request(
            String method,
            String path,
            Map<String, List<String>> queryParams,
            Headers headers,
            byte[] body,
            Map<String, List<String>> formParams
    ) {
        this.method = method;
        this.path = path;
        this.queryParams = queryParams;
        this.headers = headers;
        this.body = body;
        this.formParams = formParams != null ? formParams : new HashMap<>();
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public Map<String, List<String>> getQueryParams() {
        return queryParams;
    }

    public Headers getHeaders() {
        return headers;
    }

    public byte[] getBody() {
        return body;
    }

    public Map<String, List<String>> getAllFormParams() {
        return Collections.unmodifiableMap(formParams);
    }

    public String getPostParam(String name) {
        List<String> values = formParams.get(name);
        return values != null && !values.isEmpty() ? values.get(0) : null;
    }

    public List<String> getPostParams(String name) {
        return formParams.getOrDefault(name, List.of());
    }
}




