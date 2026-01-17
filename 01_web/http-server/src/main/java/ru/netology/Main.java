package ru.netology;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class Main {
  public static void main(String[] args) throws IOException {

    var server = new Server(8080);

    // Регистрируем хендлер для метода GET и пути /messages
    server.addHandler("GET", "/messages", (request, responseStream) -> {
      // Получаем параметры из Query String
      String lastParam = request.getQueryParam("last");
      String limitParam = request.getQueryParam("limit");


      StringBuilder responseBody = new StringBuilder();
      responseBody.append("Получены параметры:\n");
      responseBody.append("last = ").append(lastParam != null ? lastParam : "не указан").append("\n");
      responseBody.append("limit = ").append(limitParam != null ? limitParam : "не указан").append("\n");


      responseBody.append("\nВсе значения параметра 'last':\n");
      for (String value : request.getQueryParams("last")) {
        responseBody.append("- ").append(value).append("\n");
      }

      responseBody.append("\nВсе параметры запроса:\n");
      for (Map.Entry<String, List<String>> entry : request.getAllQueryParams().entrySet()) {
        responseBody.append(entry.getKey()).append(" = ").append(entry.getValue()).append("\n");
      }


      String response = "HTTP/1.1 200 OK\r\n" +
              "Content-Type: text/plain; charset=utf-8\r\n" +
              "Content-Length: " + responseBody.length() + "\r\n" +
              "Connection: close\r\n" +
              "\r\n" +
              responseBody;

      // Отправляем ответ клиенту
      responseStream.write(response.getBytes());
      responseStream.flush();
    });


    System.out.println("Запуск сервера на порту 8080...");
    server.listen();
  }
}
