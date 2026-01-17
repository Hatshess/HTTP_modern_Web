package ru.netology;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Request {
    private final String method;
    private final String path;  // путь БЕЗ query string
    private final Map<String, List<String>> queryParams;  // параметры из ?...
    private final Headers headers;
    private final byte[] body;

    public Request(
            String method,
            String path,
            Map<String, List<String>> queryParams,
            Headers headers,
            byte[] body
    ) {
        this.method = method;
        this.path = path;
        this.queryParams = queryParams;
        this.headers = headers;
        this.body = body;
    }

    public String getMethod() { return method; }
    public String getPath() { return path; }
    public Headers getHeaders() { return headers; }
    public byte[] getBody() { return body; }

    public String getQueryParam(String name) {
        List<String> values = queryParams.get(name);
        return values != null && !values.isEmpty() ? values.get(0) : null;
    }

    public List<String> getQueryParams(String name) {
        return queryParams.getOrDefault(name, List.of());
    }

    public Map<String, List<String>> getAllQueryParams() {
        return Collections.unmodifiableMap(queryParams);
    }
}






