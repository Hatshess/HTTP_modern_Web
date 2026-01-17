package ru.netology;

import java.io.IOException;
import java.util.List;

public class Main {
  public static void main(String[] args) throws IOException {
    var server = new Server(8080);

    server.addHandler("POST", "/login", (request, responseStream) -> {
      String username = request.getPostParam("username");
      String password = request.getPostParam("password");

      List<String> hobbies = request.getPostParams("hobby");
      
      StringBuilder responseBody = new StringBuilder();
      responseBody.append("Данные из формы:\n");
      responseBody.append("Логин: ").append(username != null ? username : "не указан").append("\n");
      responseBody.append("Пароль: ").append(password != null ? password : "не указан").append("\n");
      responseBody.append("Хобби:\n");
      for (String hobby : hobbies) {
        responseBody.append("- ").append(hobby).append("\n");
      }

      String response = "HTTP/1.1 200 OK\r\n" +
              "Content-Type: text/plain; charset=utf-8\r\n" +
              "Content-Length: " + responseBody.length() + "\r\n" +
              "Connection: close\r\n" +
              "\r\n" +
              responseBody;

      responseStream.write(response.getBytes());
      responseStream.flush();
    });

    System.out.println("Сервер запущен на порту 8080...");
    server.listen();
  }
}
