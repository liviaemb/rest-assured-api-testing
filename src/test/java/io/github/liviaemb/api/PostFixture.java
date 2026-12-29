package io.github.liviaemb.api;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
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
        server.createContext("/posts/", exchange -> {
            try (exchange) {
                String post = POSTS.get(exchange.getRequestURI().getPath());
                byte[] body = (post == null ? "{}" : post).getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(post == null ? 404 : 200, body.length);
                exchange.getResponseBody().write(body);
            }
        });
        server.start();
    }

    String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
