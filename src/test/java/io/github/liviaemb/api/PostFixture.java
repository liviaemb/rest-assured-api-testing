package io.github.liviaemb.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Map;

final class PostFixture implements AutoCloseable {
    private static final Map<String, String> POSTS = Map.of(
        "/posts/1", """
            {"id":1,"userId":1,"title":"Train tickets","body":"Book the morning train."}
            """,
        "/posts/11", """
            {"id":11,"userId":2,"title":"Walking tour","body":"Meet at the old station."}
            """
    );

    private final HttpServer server;

    PostFixture() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/posts", this::handle);
        server.start();
    }

    private static final ObjectMapper JSON = new ObjectMapper();

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            String post = POSTS.get(path);
            int status = 200;
            ObjectNode result = JSON.createObjectNode();
            if (path.equals("/posts") && method.equals("POST")) {
                result = JSON.readValue(exchange.getRequestBody(), ObjectNode.class);
                result.put("id", 101);
                status = 201;
            } else if (post == null) {
                status = 404;
            } else {
                ObjectNode current = JSON.readValue(post, ObjectNode.class);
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
            byte[] body = JSON.writeValueAsBytes(result);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
        }
    }

    String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
