package ru.netology;

public class Request {
    private final String method;
    private final String path;
    private final ru.netology.Headers headers;  // Явно укажите пакет
    private final byte[] body;

    public Request(String method, String path, ru.netology.Headers headers, byte[] body) {
        this.method = method;
        this.path = path;
        this.headers = headers;
        this.body = body;
    }

    public String getMethod() { return method; }
    public String getPath() { return path; }
    public Headers getHeaders() { return headers; }
    public byte[] getBody() { return body; }
}


