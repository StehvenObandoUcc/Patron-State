package com.lockerflow.presentation;

import com.lockerflow.application.LockerRegistry;
import com.lockerflow.domain.model.Locker;
import com.lockerflow.domain.model.Parcel;
import com.lockerflow.domain.model.Role;
import com.lockerflow.domain.model.User;
import com.lockerflow.infrastructure.storage.UserRepository;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class WebServer {
    private final LockerRegistry registry;
    private final UserRepository userRepository;
    private HttpServer server;

    public WebServer(LockerRegistry registry, UserRepository userRepository) {
        this.registry = registry;
        this.userRepository = userRepository;
    }

    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", exchange -> {
            if ("GET".equals(exchange.getRequestMethod())) {
                try {
                    Path path = Paths.get("src/public/index.html");
                    byte[] response;
                    if (Files.exists(path)) {
                        response = Files.readAllBytes(path);
                        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                        exchange.sendResponseHeaders(200, response.length);
                    } else {
                        response = "index.html no encontrado".getBytes();
                        exchange.sendResponseHeaders(404, response.length);
                    }
                    OutputStream os = exchange.getResponseBody();
                    os.write(response);
                    os.close();
                } catch (Exception e) {
                    sendResponse(exchange, 500, "Error: " + e.getMessage());
                }
            }
        });

        server.createContext("/api/users", this::handleUsers);
        server.createContext("/api/users/delete", this::handleDeleteUser);
        server.createContext("/api/lockers", this::handleLockers);
        server.createContext("/api/lockers/add", this::handleAddLocker);
        server.createContext("/api/lockers/delete", this::handleDeleteLocker);
        server.createContext("/api/book", this::handleBook);
        server.createContext("/api/deposit", this::handleDeposit);
        server.createContext("/api/withdraw", this::handleWithdraw);

        server.setExecutor(null);
        server.start();
        System.out.println("Servidor web inicializado en http://localhost:" + port);
    }

    private void handleUsers(HttpExchange exchange) throws IOException {
        if ("GET".equals(exchange.getRequestMethod())) {
            StringBuilder json = new StringBuilder("[");
            var users = userRepository.getAll();
            for (int i = 0; i < users.size(); i++) {
                User u = users.get(i);
                json.append(String.format("{\"id\":\"%s\",\"name\":\"%s\",\"role\":\"%s\"}", u.getId(), u.getName(),
                        u.getRole()));
                if (i < users.size() - 1)
                    json.append(",");
            }
            json.append("]");
            sendJsonResponse(exchange, 200, json.toString());
        } else if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> body = parseFormData(exchange);
            try {
                String id = body.get("id");
                String name = body.get("name");
                Role role = Role.valueOf(body.get("role"));
                userRepository.addUser(new User(id, name, role));
                sendJsonResponse(exchange, 200, "{\"status\":\"ok\"}");
            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    private void handleDeleteUser(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> body = parseFormData(exchange);
            try {
                userRepository.removeUser(body.get("userId"));
                sendJsonResponse(exchange, 200, "{\"status\":\"ok\"}");
            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    private void handleLockers(HttpExchange exchange) throws IOException {
        if ("GET".equals(exchange.getRequestMethod())) {
            StringBuilder json = new StringBuilder("[");
            var lockers = registry.getAllLockers();
            for (int i = 0; i < lockers.size(); i++) {
                Locker l = lockers.get(i);
                String status = l.getCurrentStatus().getStatusName();
                String parcelInfo = l.getParcel().map(p -> p.getTrackingId() + " para " + p.getRecipientName())
                        .orElse("");
                String tokenInfo = l.getTokenOpt().map(t -> t.getCode()).orElse("");

                json.append(String.format("{\"id\":\"%s\",\"status\":\"%s\",\"parcel\":\"%s\",\"token\":\"%s\"}",
                        l.getId(), status, parcelInfo, tokenInfo));
                if (i < lockers.size() - 1)
                    json.append(",");
            }
            json.append("]");
            sendJsonResponse(exchange, 200, json.toString());
        }
    }

    private void handleAddLocker(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> body = parseFormData(exchange);
            try {
                registry.createLocker(body.get("lockerId"));
                sendJsonResponse(exchange, 200, "{\"status\":\"ok\"}");
            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    private void handleDeleteLocker(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> body = parseFormData(exchange);
            try {
                registry.deleteLocker(body.get("lockerId"));
                sendJsonResponse(exchange, 200, "{\"status\":\"ok\"}");
            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    private void handleBook(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> body = parseFormData(exchange);
            try {
                String courierId = body.get("userId");
                String lockerId = body.get("lockerId");
                Optional<Locker> bookedOpt;
                if (lockerId != null && !lockerId.isEmpty()) {
                    bookedOpt = registry.bookSpecificLocker(courierId, lockerId);
                } else {
                    bookedOpt = registry.bookLocker(courierId);
                }
                
                if (bookedOpt.isEmpty()) {
                    sendJsonResponse(exchange, 400, "{\"error\":\"No hay casilleros disponibles\"}");
                } else {
                    sendJsonResponse(exchange, 200, "{\"id\":\"" + bookedOpt.get().getId() + "\"}");
                }
            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    private void handleDeposit(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> body = parseFormData(exchange);
            try {
                String userId = body.get("userId");
                String lockerId = body.get("lockerId");
                Parcel parcel = new Parcel(body.get("trackingId"), body.get("recipientName"));

                String token = registry.processDeposit(userId, lockerId, parcel);
                sendJsonResponse(exchange, 200, "{\"token\":\"" + token + "\"}");
            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    private void handleWithdraw(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> body = parseFormData(exchange);
            try {
                registry.processWithdrawal(body.get("userId"), body.get("lockerId"), body.get("token"));
                sendJsonResponse(exchange, 200, "{\"status\":\"ok\"}");
            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    private void sendJsonResponse(HttpExchange exchange, int code, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        sendResponse(exchange, code, response);
    }

    private void sendResponse(HttpExchange exchange, int code, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(code, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private Map<String, String> parseFormData(HttpExchange exchange) throws IOException {
        Scanner scanner = new Scanner(exchange.getRequestBody(), StandardCharsets.UTF_8.name());
        String data = scanner.useDelimiter("\\A").hasNext() ? scanner.next() : "";
        scanner.close();

        Map<String, String> result = new HashMap<>();
        if (data.isEmpty())
            return result;

        for (String param : data.split("&")) {
            String[] pair = param.split("=");
            if (pair.length > 1) {
                result.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
            } else {
                result.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8), "");
            }
        }
        return result;
    }
}
