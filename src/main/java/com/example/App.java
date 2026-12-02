package com.example;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class App {

    private HttpServer server;

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public double divide(double a, double b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }

    public void startServer(int port) throws IOException {

        server = HttpServer.create(
            new InetSocketAddress("0.0.0.0", port), 0
        );

        server.createContext("/", exchange -> {

            String response = """
                Java Calculator Application

                Available operations:

                /calculate?operation=add&a=10&b=5
                /calculate?operation=subtract&a=10&b=5
                /calculate?operation=multiply&a=10&b=5
                /calculate?operation=divide&a=10&b=5
                """;

            sendResponse(exchange, 200, response);
        });

        server.createContext("/calculate", exchange -> {

            try {
                Map<String, String> params =
                    getQueryParameters(exchange);

                String operation = params.get("operation");

                double a = Double.parseDouble(params.get("a"));
                double b = Double.parseDouble(params.get("b"));

                double result;

                switch (operation) {
                    case "add" ->
                        result = add((int) a, (int) b);

                    case "subtract" ->
                        result = subtract((int) a, (int) b);

                    case "multiply" ->
                        result = multiply((int) a, (int) b);

                    case "divide" ->
                        result = divide(a, b);

                    default ->
                        throw new IllegalArgumentException(
                            "Invalid operation"
                        );
                }

                sendResponse(exchange, 200, "Result: " + result);

            } catch (Exception e) {
                sendResponse(
                    exchange, 400, "Error: " + e.getMessage()
                );
            }
        });

        server.start();
    }

    public void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private static Map<String, String> getQueryParameters(
        HttpExchange exchange
    ) {

        Map<String, String> params = new HashMap<>();

        String query = exchange.getRequestURI().getRawQuery();

        if (query != null) {

            for (String pair : query.split("&")) {

                String[] parts = pair.split("=", 2);

                String key = URLDecoder.decode(
                    parts[0], StandardCharsets.UTF_8
                );

                String value = parts.length > 1
                    ? URLDecoder.decode(
                        parts[1], StandardCharsets.UTF_8
                    )
                    : "";

                params.put(key, value);
            }
        }

        return params;
    }

    private static void sendResponse(
        HttpExchange exchange,
        int status,
        String response
    ) throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "text/plain; charset=UTF-8"
        );

        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    public static void main(String[] args) throws IOException {

        App app = new App();

        app.startServer(8081);

        System.out.println(
            "Calculator server running on port 8081"
        );
    }
}
