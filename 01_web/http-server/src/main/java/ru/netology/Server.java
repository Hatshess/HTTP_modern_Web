package ru.netology;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class Server {
    private final int port;
    private final ExecutorService executor;
    private final Map<String, Map<String, Handler>> handlers = new HashMap<>();

    public Server(int port) {
        this.port = port;
        this.executor = Executors.newFixedThreadPool(64);
    }

    public void addHandler(String method, String path, Handler handler) {
        handlers.computeIfAbsent(method, k -> new HashMap<>())
                .put(path, handler);
    }

    public void listen() throws IOException {
        try (var serverSocket = new ServerSocket(port)) {
            System.out.println("Сервер запущен на порту " + port);

            while (true) {
                var socket = serverSocket.accept();
                executor.submit(() -> handleConnection(socket));
            }
        }
    }

    private void handleConnection(Socket socket) {
        try (socket;
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             var out = new BufferedOutputStream(socket.getOutputStream())
        ) {
            var request = parseRequest(in);
            if (request == null) {
                sendError(out, 400, "Bad Request");
                return;
            }

            Handler handler = findHandler(request.getMethod(), request.getPath());
            if (handler == null) {
                sendError(out, 404, "Not Found");
                return;
            }

            handler.handle(request, out);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Request parseRequest(BufferedReader in) throws IOException {
        String requestLine = in.readLine();
        if (requestLine == null || requestLine.isEmpty()) return null;

        String[] parts = requestLine.split(" ");
        if (parts.length != 3) return null;

        String method = parts[0];
        String uri = parts[1];

        int queryIndex = uri.indexOf('?');
        String path;
        Map<String, List<String>> queryParams = new HashMap<>();

        if (queryIndex != -1) {
            path = uri.substring(0, queryIndex);
            String queryString = uri.substring(queryIndex + 1);
            List<NameValuePair> pairs = URLEncodedUtils.parse(queryString, StandardCharsets.UTF_8);
            queryParams = pairs.stream()
                    .collect(Collectors.groupingBy(
                            NameValuePair::getName,
                            Collectors.mapping(NameValuePair::getValue, Collectors.toList())
                    ));
        } else {
            path = uri;
        }

        Headers headers = new Headers();
        String line;
        while ((line = in.readLine()) != null && !line.isEmpty()) {
            int separator = line.indexOf(':');
            if (separator > 0) {
                String key = line.substring(0, separator);
                String value = line.substring(separator + 1).trim();
                headers.add(key, value);
            }
        }

        String contentLengthStr = headers.get("content-length");
        int contentLength = (contentLengthStr != null)
                ? Integer.parseInt(contentLengthStr)
                : 0;

        byte[] body = new byte[contentLength];
        for (int i = 0; i < contentLength; i++) {
            body[i] = (byte) in.read();
        }

        Map<String, List<String>> formParams = new HashMap<>();
        String contentType = headers.get("content-type");
        if (contentType != null && contentType.contains("application/x-www-form-urlencoded")) {
            String bodyStr = new String(body, StandardCharsets.UTF_8);
            List<NameValuePair> pairs = URLEncodedUtils.parse(bodyStr, StandardCharsets.UTF_8);
            formParams = pairs.stream()
                    .collect(Collectors.groupingBy(
                            NameValuePair::getName,
                            Collectors.mapping(NameValuePair::getValue, Collectors.toList())
                    ));
        }

        return new Request(method, path, queryParams, headers, body, formParams);
    }


    private Handler findHandler(String method, String path) {
        Map<String, Handler> methodHandlers = handlers.get(method);
        if (methodHandlers == null) return null;
        return methodHandlers.get(path);  // ищем только по path (без query string)
    }

    private void sendError(BufferedOutputStream out, int code, String message) throws IOException {
        String response = String.format(
                ("HTTP/1.1 %d %s\r\n" +
                        "Content-Length: 0\r\n" +
                        "Connection: close\r\n" +
                        "\r\n"), code, message);
        out.write(response.getBytes());
        out.flush();
    }
}

