package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class AppTest {

    private App calculator;
    private HttpClient client;
    private final int port = 18080;

    @BeforeEach
    void setUp() throws Exception {
        calculator = new App();
        client = HttpClient.newHttpClient();
        calculator.startServer(port);
    }

    @AfterEach
    void tearDown() {
        calculator.stopServer();
    }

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

    @Test
    void testHomeEndpoint() throws Exception {
        HttpResponse<String> response = sendRequest("/");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Java Calculator Application"));
    }

    @Test
    void testAdditionEndpoint() throws Exception {
        HttpResponse<String> response =
            sendRequest("/calculate?operation=add&a=10&b=5");
        assertEquals(200, response.statusCode());
        assertEquals("Result: 15.0", response.body());
    }

    @Test
    void testSubtractionEndpoint() throws Exception {
        HttpResponse<String> response =
            sendRequest("/calculate?operation=subtract&a=10&b=5");
        assertEquals(200, response.statusCode());
        assertEquals("Result: 5.0", response.body());
    }

    @Test
    void testMultiplicationEndpoint() throws Exception {
        HttpResponse<String> response =
            sendRequest("/calculate?operation=multiply&a=10&b=5");
        assertEquals(200, response.statusCode());
        assertEquals("Result: 50.0", response.body());
    }

    @Test
    void testDivisionEndpoint() throws Exception {
        HttpResponse<String> response =
            sendRequest("/calculate?operation=divide&a=10&b=5");
        assertEquals(200, response.statusCode());
        assertEquals("Result: 2.0", response.body());
    }

    @Test
    void testDivisionByZeroEndpoint() throws Exception {
        HttpResponse<String> response =
            sendRequest("/calculate?operation=divide&a=10&b=0");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Cannot divide by zero"));
    }

    @Test
    void testInvalidOperationEndpoint() throws Exception {
        HttpResponse<String> response =
            sendRequest("/calculate?operation=power&a=10&b=5");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Invalid operation"));
    }

    @Test
    void testInvalidNumberEndpoint() throws Exception {
        HttpResponse<String> response =
            sendRequest("/calculate?operation=add&a=abc&b=5");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Error:"));
    }

    private HttpResponse<String> sendRequest(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + path))
            .GET()
            .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
