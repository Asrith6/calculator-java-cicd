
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

    // Calculator methods used by JUnit tests
    public double add(double a, double b) {
        return a + b;
    }

    public double subtract(double a, double b) {
        return a - b;
    }

    public double multiply(double a, double b) {
        return a * b;
    }

    public double divide(double a, double b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }

    // Start server on the requested port
    public void startServer(int port) throws IOException {

        server = HttpServer.create(
                new InetSocketAddress("0.0.0.0", port), 0);

        server.createContext("/calculate", this::handleCalculation);
        server.createContext("/", this::handleHome);

        server.start();

        System.out.println("Calculator server running on port " + port);
    }

    // Stop server after tests
    public void stopServer() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    // Main method for production deployment
    public static void main(String[] args) throws IOException {
        App app = new App();
        app.startServer(8081);
    }

    // Serve calculator UI
    private void handleHome(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestURI().getPath().equals("/")) {
            sendResponse(exchange, 404, "Page not found", "text/plain");
            return;
        }

        sendResponse(exchange, 200, htmlPage(), "text/html");
    }

    // Handle calculation requests
    private void handleCalculation(HttpExchange exchange) throws IOException {

        try {
            Map<String, String> params = new HashMap<>();

            String query = exchange.getRequestURI().getRawQuery();

            if (query != null) {
                for (String pair : query.split("&")) {
                    String[] parts = pair.split("=", 2);

                    if (parts.length == 2) {
                        params.put(
                                URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                                URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                        );
                    }
                }
            }

            double a = Double.parseDouble(params.get("a"));
            double b = Double.parseDouble(params.get("b"));
            String operation = params.get("operation");

            double result;

            switch (operation) {
                case "add":
                    result = add(a, b);
                    break;

                case "subtract":
                    result = subtract(a, b);
                    break;

                case "multiply":
                    result = multiply(a, b);
                    break;

                case "divide":
                    result = divide(a, b);
                    break;

                default:
                    sendResponse(exchange, 400, "Invalid operation", "text/plain");
                    return;
            }

            sendResponse(
                    exchange, 200,
                    "Result: " + result,
                    "text/plain"
            );

        } catch (IllegalArgumentException e) {

            String message = e.getMessage() != null
                    && e.getMessage().equals("Cannot divide by zero")
                    ? e.getMessage()
                    : "Error: Please enter valid numbers";

            sendResponse(exchange, 400, message, "text/plain");

        } catch (Exception e) {

            sendResponse(
                    exchange, 400,
                    "Error: Please enter valid numbers",
                    "text/plain"
            );
        }
    }

    private void sendResponse(
            HttpExchange exchange,
            int status,
            String response,
            String contentType
    ) throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", contentType + "; charset=UTF-8");

        exchange.getResponseHeaders().set(
                "X-Content-Type-Options", "nosniff");

        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    // Frontend HTML, CSS and JavaScript
    private String htmlPage() {

        return """
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">

            <title>CalcPro - Java Calculator</title>

            <style>
                * {
                    box-sizing: border-box;
                    margin: 0;
                    padding: 0;
                }

                body {
                    min-height: 100vh;
                    display: flex;
                    justify-content: center;
                    align-items: center;
                    padding: 20px;
                    font-family: Arial, sans-serif;
                    background: linear-gradient(135deg, #101827, #263b59);
                    color: white;
                }

                .container {
                    width: 100%;
                    max-width: 390px;
                    padding: 28px;
                    border: 1px solid #ffffff20;
                    border-radius: 24px;
                    background: #182538;
                    box-shadow: 0 25px 60px #0006;
                }

                .header {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    margin-bottom: 25px;
                }

                .brand {
                    font-size: 23px;
                    font-weight: bold;
                }

                .status {
                    color: #4ade80;
                    font-size: 12px;
                }

                .display {
                    background: #101827;
                    border-radius: 16px;
                    padding: 20px;
                    margin-bottom: 20px;
                    text-align: right;
                    min-height: 110px;
                    overflow-wrap: anywhere;
                }

                .expression {
                    color: #94a3b8;
                    font-size: 14px;
                    min-height: 20px;
                }

                .result {
                    font-size: 36px;
                    font-weight: bold;
                    margin-top: 12px;
                }

                .keys {
                    display: grid;
                    grid-template-columns: repeat(4, 1fr);
                    gap: 10px;
                }

                button {
                    border: none;
                    border-radius: 12px;
                    padding: 19px 8px;
                    font-size: 19px;
                    font-weight: bold;
                    cursor: pointer;
                    color: white;
                    background: #304158;
                    transition: 0.15s;
                }

                button:hover {
                    filter: brightness(1.2);
                    transform: translateY(-2px);
                }

                button:active {
                    transform: scale(0.96);
                }

                .operator {
                    background: #2563eb;
                }

                .clear {
                    background: #b45353;
                }

                .equal {
                    background: #16a34a;
                }

                .history {
                    margin-top: 24px;
                    border-top: 1px solid #ffffff20;
                    padding-top: 18px;
                }

                .history h3 {
                    font-size: 14px;
                    color: #94a3b8;
                    margin-bottom: 10px;
                }

                .history-item {
                    font-size: 13px;
                    padding: 6px 0;
                    color: #cbd5e1;
                }

                .message {
                    min-height: 18px;
                    margin-top: 12px;
                    color: #fca5a5;
                    font-size: 13px;
                }

                .footer {
                    text-align: center;
                    margin-top: 20px;
                    color: #64748b;
                    font-size: 11px;
                }
            </style>
        </head>

        <body>

        <main class="container">

            <div class="header">
                <div class="brand">⚡ CalcPro</div>
                <div class="status">● Online</div>
            </div>

            <section class="display">
                <div class="expression" id="expression">
                    Java Calculator Application
                </div>

                <div class="result" id="result">0</div>
            </section>

            <section class="keys">

                <button class="clear" onclick="clearAll()">AC</button>
                <button onclick="backspace()">⌫</button>
                <button class="operator" onclick="chooseOperation('divide')">÷</button>
                <button class="operator" onclick="chooseOperation('multiply')">×</button>

                <button onclick="appendNumber('7')">7</button>
                <button onclick="appendNumber('8')">8</button>
                <button onclick="appendNumber('9')">9</button>
                <button class="operator" onclick="chooseOperation('subtract')">−</button>

                <button onclick="appendNumber('4')">4</button>
                <button onclick="appendNumber('5')">5</button>
                <button onclick="appendNumber('6')">6</button>
                <button class="operator" onclick="chooseOperation('add')">+</button>

                <button onclick="appendNumber('1')">1</button>
                <button onclick="appendNumber('2')">2</button>
                <button onclick="appendNumber('3')">3</button>
                <button class="equal" onclick="calculate()">=</button>

                <button onclick="appendNumber('0')" style="grid-column: span 2">0</button>
                <button onclick="appendNumber('.')">.</button>
                <button onclick="clearAll()">C</button>

            </section>

            <div class="message" id="message"></div>

            <section class="history">
                <h3>RECENT CALCULATIONS</h3>
                <div id="history">
                    <div class="history-item">No calculations yet</div>
                </div>
            </section>

            <div class="footer">CalcPro · Powered by Java</div>

        </main>

        <script>

            let current = "0";
            let previous = null;
            let operation = null;
            let resetNext = false;
            let historyItems = [];

            const resultDisplay = document.getElementById("result");
            const expressionDisplay = document.getElementById("expression");
            const messageDisplay = document.getElementById("message");

            function updateDisplay() {
                resultDisplay.textContent = current;
            }

            function appendNumber(number) {

                messageDisplay.textContent = "";

                if (resetNext) {
                    current = "0";
                    resetNext = false;
                }

                if (number === "." && current.includes(".")) return;

                if (current === "0" && number !== ".") {
                    current = number;
                } else {
                    current += number;
                }

                updateDisplay();
            }

            function chooseOperation(selected) {

                if (operation !== null && !resetNext) {
                    calculate();
                }

                previous = current;
                operation = selected;
                resetNext = true;

                const symbols = {
                    add: "+",
                    subtract: "−",
                    multiply: "×",
                    divide: "÷"
                };

                expressionDisplay.textContent =
                    previous + " " + symbols[selected];

                messageDisplay.textContent = "";
            }

            async function calculate() {

                if (operation === null || previous === null) return;

                const a = previous;
                const b = current;
                const selected = operation;

                const symbols = {
                    add: "+",
                    subtract: "−",
                    multiply: "×",
                    divide: "÷"
                };

                try {

                    const params = new URLSearchParams({
                        a: a,
                        b: b,
                        operation: selected
                    });

                    const response = await fetch("/calculate?" + params);
                    const data = await response.text();

                    if (!response.ok) {
                        throw new Error(data);
                    }

                    const result = data.replace("Result: ", "");

                    expressionDisplay.textContent =
                        a + " " + symbols[selected] + " " + b + " =";

                    current = result;
                    updateDisplay();

                    historyItems.unshift(
                        a + " " + symbols[selected] + " " + b + " = " + result
                    );

                    historyItems = historyItems.slice(0, 5);

                    document.getElementById("history").innerHTML =
                        historyItems.map(item =>
                            "<div class='history-item'></div>"
                        ).join("");

                    document.querySelectorAll(".history-item").forEach(
                        (element, index) => {
                            if (index < historyItems.length) {
                                element.textContent = historyItems[index];
                            }
                        }
                    );

                    previous = null;
                    operation = null;
                    resetNext = true;

                } catch (error) {
                    messageDisplay.textContent = error.message;
                }
            }

            function clearAll() {

                current = "0";
                previous = null;
                operation = null;
                resetNext = false;

                expressionDisplay.textContent = "Ready to calculate";
                messageDisplay.textContent = "";

                updateDisplay();
            }

            function backspace() {

                if (resetNext) return;

                current = current.length > 1
                    ? current.slice(0, -1)
                    : "0";

                updateDisplay();
            }

            document.addEventListener("keydown", event => {

                if (/^[0-9.]$/.test(event.key)) {
                    appendNumber(event.key);
                } else if (event.key === "Enter" || event.key === "=") {
                    event.preventDefault();
                    calculate();
                } else if (event.key === "Escape") {
                    clearAll();
                } else if (event.key === "Backspace") {
                    backspace();
                } else if (event.key === "+") {
                    chooseOperation("add");
                } else if (event.key === "-") {
                    chooseOperation("subtract");
                } else if (event.key === "*") {
                    chooseOperation("multiply");
                } else if (event.key === "/") {
                    event.preventDefault();
                    chooseOperation("divide");
                }
            });

        </script>

        </body>
        </html>
        """;
    }
}
