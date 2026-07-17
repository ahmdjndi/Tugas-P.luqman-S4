package app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class WebSocketApp {
    public static void main(String[] args) throws Exception {
        int httpPort = 8080;
        int websocketPort = 8887;

        ChatWebSocketServer websocketServer = new ChatWebSocketServer(new InetSocketAddress("0.0.0.0", websocketPort));
        websocketServer.start();

        HttpServer httpServer = HttpServer.create(new InetSocketAddress("0.0.0.0", httpPort), 0);
        httpServer.createContext("/", new StaticFileHandler("/public/index.html", "text/html; charset=UTF-8"));
        httpServer.createContext("/app.js", new StaticFileHandler("/public/app.js", "application/javascript; charset=UTF-8"));
        httpServer.setExecutor(null);
        httpServer.start();

        System.out.println("HTTP client lokal : http://localhost:" + httpPort);
        System.out.println("HTTP client LAN/VPN: http://IP_SERVER:" + httpPort);
        System.out.println("WebSocket port    : " + websocketPort);
        System.out.println("Catatan firewall  : buka TCP port " + httpPort + " dan " + websocketPort);
        System.out.println("Press Ctrl+C to stop.");
    }

    private static final class ChatWebSocketServer extends WebSocketServer {
        private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
        private final Set<WebSocket> clients = ConcurrentHashMap.newKeySet();

        private ChatWebSocketServer(InetSocketAddress address) {
            super(address);
        }

        @Override
        public void onOpen(WebSocket connection, ClientHandshake handshake) {
            clients.add(connection);
            String name = clientName(connection);
            broadcastSystemMessage(name + " joined the chat");
        }

        @Override
        public void onClose(WebSocket connection, int code, String reason, boolean remote) {
            clients.remove(connection);
            String name = clientName(connection);
            broadcastSystemMessage(name + " left the chat");
        }

        @Override
        public void onMessage(WebSocket connection, String message) {
            String sender = clientName(connection);
            String trimmedMessage = message == null ? "" : message.trim();
            if (trimmedMessage.isEmpty()) {
                connection.send("[server] Message cannot be empty");
                return;
            }

            String payload = String.format("[%s] %s: %s", now(), sender, trimmedMessage);
            for (WebSocket client : clients) {
                client.send(payload);
            }
        }

        @Override
        public void onError(WebSocket connection, Exception exception) {
            System.err.println("WebSocket error: " + exception.getMessage());
        }

        @Override
        public void onStart() {
            System.out.println("WebSocket server started on port " + getPort());
        }

        private void broadcastSystemMessage(String message) {
            String payload = String.format("[%s] server: %s", now(), message);
            for (WebSocket client : clients) {
                client.send(payload);
            }
            System.out.println(payload);
        }

        private String clientName(WebSocket connection) {
            String resource = connection.getResourceDescriptor();
            if (resource == null || resource.isBlank() || !resource.contains("name=")) {
                return "anonymous";
            }

            try {
                URI uri = URI.create("ws://localhost" + resource);
                String query = uri.getQuery();
                if (query == null || query.isBlank()) {
                    return "anonymous";
                }

                for (String pair : query.split("&")) {
                    String[] parts = pair.split("=", 2);
                    if (parts.length == 2 && "name".equals(parts[0])) {
                        String value = parts[1].replace('+', ' ');
                        return value.isBlank() ? "anonymous" : value;
                    }
                }
            } catch (IllegalArgumentException ignored) {
                return "anonymous";
            }

            return "anonymous";
        }

        private String now() {
            return LocalTime.now().format(TIME_FORMAT);
        }
    }

    private static final class StaticFileHandler implements HttpHandler {
        private final String resourcePath;
        private final String contentType;

        private StaticFileHandler(String resourcePath, String contentType) {
            this.resourcePath = resourcePath;
            this.contentType = contentType;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            try (InputStream resourceStream = WebSocketApp.class.getResourceAsStream(resourcePath)) {
                if (resourceStream == null) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }

                byte[] body = resourceStream.readAllBytes();
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, body.length);
                try (OutputStream responseBody = exchange.getResponseBody()) {
                    responseBody.write(body);
                }
            }
        }
    }
}
