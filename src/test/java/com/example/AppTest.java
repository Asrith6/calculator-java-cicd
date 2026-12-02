
package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class AppTest {

    App calculator = new App();

    @Test
    void testAddition() {
        assertEquals(15, calculator.add(10, 5));
    }

    @Test
    void testSubtraction() {
        assertEquals(5, calculator.subtract(10, 5));
    }

    @Test
    void testMultiplication() {
        assertEquals(50, calculator.multiply(10, 5));
    }

    @Test
    void testDivision() {
        assertEquals(2.0, calculator.divide(10, 5));
    }

    @Test
    void testDivisionByZero() {
        assertThrows(
            IllegalArgumentException.class,
            () -> calculator.divide(10, 0)
        );
    }

    private App serverApp;
    private final HttpClient client = HttpClient.newHttpClient();
    private final int port = 18080;

    @BeforeEach
    void startServer() throws IOException {
        serverApp = new App();
        serverApp.startServer(port);
    }

    @AfterEach
    void stopServer() {
        serverApp.stopServer();
    }

    private String sendRequest(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + path))
            .GET()
            .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString())
            .body();
    }

    @Test
    void testHomeEndpoint() throws Exception {
        String response = sendRequest("/");
        assertTrue(response.contains("Java Calculator Application"));
    }

    @Test
    void testAddEndpoint() throws Exception {
        assertEquals(
            "Result: 15.0",
            sendRequest("/calculate?operation=add&a=10&b=5")
        );
    }

    @Test
    void testSubtractEndpoint() throws Exception {
        assertEquals(
            "Result: 5.0",
            sendRequest("/calculate?operation=subtract&a=10&b=5")
        );
    }

    @Test
    void testMultiplyEndpoint() throws Exception {
        assertEquals(
            "Result: 50.0",
            sendRequest("/calculate?operation=multiply&a=10&b=5")
        );
    }

    @Test
    void testDivideEndpoint() throws Exception {
        assertEquals(
            "Result: 2.0",
            sendRequest("/calculate?operation=divide&a=10&b=5")
        );
    }

    @Test
    void testDivideByZeroEndpoint() throws Exception {
        assertTrue(
            sendRequest("/calculate?operation=divide&a=10&b=0")
                .contains("Cannot divide by zero")
        );
    }

    @Test
    void testInvalidOperationEndpoint() throws Exception {
        assertTrue(
            sendRequest("/calculate?operation=invalid&a=10&b=5")
                .contains("Invalid operation")
        );
    }

    @Test
    void testInvalidNumberEndpoint() throws Exception {
        assertTrue(
            sendRequest("/calculate?operation=add&a=abc&b=5")
                .contains("Error:")
        );
    }
}
