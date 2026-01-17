package ru.netology;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
        String path = parts[1];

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
        int contentLength = contentLengthStr != null ? Integer.parseInt(contentLengthStr) : 0;

        byte[] body = new byte[contentLength];
        for (int i = 0; i < contentLength; i++) {
            body[i] = (byte) in.read();
        }

        return new Request(method, path, headers, body);
    }

    private Handler findHandler(String method, String path) {
        Map<String, Handler> methodHandlers = handlers.get(method);
        if (methodHandlers == null) return null;
        return methodHandlers.get(path);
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

