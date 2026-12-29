package io.github.liviaemb.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;

final class PostFixture implements AutoCloseable {
    private static final ObjectMapper JSON = new ObjectMapper();

    private static ObjectNode post(int id) {
        return JSON.createObjectNode().put("id", id).put("userId", (id - 1) / 10 + 1)
            .put("title", "Trip " + id).put("body", "Book a train for trip " + id);
    }

    private static ArrayNode posts(String query) {
        ArrayNode rows = JSON.createArrayNode();
        for (int id = 1; id <= 100; id++) {
            ObjectNode row = post(id);
            if (query == null || query.equals("userId=" + row.get("userId").asInt())) {
                rows.add(row);
            }
        }
        return rows;
    }

    private static ArrayNode comments(int postId) {
        ArrayNode rows = JSON.createArrayNode();
        for (int i = 1; i <= 5; i++) {
            int id = (postId - 1) * 5 + i;
            rows.addObject().put("id", id).put("postId", postId).put("name", "Travel tip")
                .put("email", "guest" + id + "@example.org").put("body", "Tip " + id);
        }
        return rows;
    }

    private final HttpServer server;

    PostFixture() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/posts", this::handle);
        server.createContext("/comments", this::handle);
        server.start();
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            String query = exchange.getRequestURI().getQuery();
            String identifier = "([1-9][0-9]?|100)";
            if (method.equals("GET")) {
                if (path.equals("/posts")) {
                    send(exchange, 200, posts(query));
                    return;
                }
                if (path.matches("/posts/" + identifier + "/comments")) {
                    send(exchange, 200, comments(Integer.parseInt(path.split("/")[2])));
                    return;
                }
                if (path.equals("/comments") && query != null && query.matches("postId=" + identifier)) {
                    send(exchange, 200, comments(Integer.parseInt(query.substring(7))));
                    return;
                }
            }
            int status = 200;
            ObjectNode result = JSON.createObjectNode();
            if (path.equals("/posts") && method.equals("POST")) {
                result = JSON.readValue(exchange.getRequestBody(), ObjectNode.class);
                result.put("id", 101);
                status = 201;
            } else if (!path.matches("/posts/" + identifier)) {
                status = 404;
            } else {
                ObjectNode current = post(Integer.parseInt(path.substring(7)));
                switch (method) {
                    case "GET" -> result = current;
                    case "PUT" -> {
                        result = JSON.readValue(exchange.getRequestBody(), ObjectNode.class);
                        result.set("id", current.get("id"));
                    }
                    case "PATCH" -> result = current.setAll(
                        JSON.readValue(exchange.getRequestBody(), ObjectNode.class));
                    case "DELETE" -> { /* JSONPlaceholder returns {}. */ }
                    default -> status = 405;
                }
            }
            send(exchange, status, result);
        }
    }

    private void send(HttpExchange exchange, int status, Object result) throws IOException {
        byte[] body = JSON.writeValueAsBytes(result);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
    }

    String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
