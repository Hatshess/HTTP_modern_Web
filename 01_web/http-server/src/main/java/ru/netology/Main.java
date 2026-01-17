package ru.netology;

import java.io.IOException;

public class Main {
  public static void main(String[] args) throws IOException {
    var server = new Server(9999);

    // Обработчик для GET /messages
    server.addHandler("GET",
            "/messages",
            (request,
             out) -> {
      String response = "HTTP/1.1 200 OK\r\n" +
              "Content-Type: text/plain\r\n" +
              "Content-Length: 13\r\n" +
              "Connection: close\r\n" +
              "\r\n" +
              "Hello, world!";
      out.write(response.getBytes());
      out.flush();
    });

    // Обработчик для POST /messages
    server.addHandler("POST", "/messages", (request,
                                            out) -> {
      String body = new String(request.getBody());
      String response = "HTTP/1.1 200 OK\r\n" +
              "Content-Type: text/plain\r\n" +
              "Content-Length: " + (body.length() + 7) + "\r\n" +
              "Connection: close\r\n" +
              "\r\n" +
              "Echo: " + body;
      out.write(response.getBytes());
      out.flush();
    });

    server.listen();
  }
}
