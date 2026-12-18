package com.pcforge.ui.utils;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Web server tĩnh rất nhẹ (JDK có sẵn, không cần cài gì thêm) để phục vụ thư mục webapp/ tại http://localhost:<cổng>/.
 * Test tự bật server trước khi chạy và tắt sau khi chạy xong, nên chạy được cả trên máy cá nhân lẫn GitHub Actions.
 */
public final class StaticServer {
    private static HttpServer server;
    private static String url;

    private StaticServer() {}

    public static synchronized String start(Path webRoot) {
        if (server != null) {
            return url;
        }
        try {
            Path root = webRoot.toAbsolutePath().normalize();
            // cổng 0 = hệ điều hành tự chọn cổng trống, không bao giờ trùng với chương trình khác
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", exchange -> {
                try (exchange) {
                    String path = exchange.getRequestURI().getPath();
                    if (path.equals("/")) {
                        path = "/index.html";
                    }
                    Path file = root.resolve(path.substring(1)).normalize();
                    if (!file.startsWith(root) || !Files.isRegularFile(file)) {
                        exchange.sendResponseHeaders(404, -1);
                        return;
                    }
                    byte[] body = Files.readAllBytes(file);
                    exchange.getResponseHeaders().set("Content-Type", contentType(file.toString()));
                    exchange.sendResponseHeaders(200, body.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(body);
                    }
                }
            });
            server.start();
            url = "http://localhost:" + server.getAddress().getPort() + "/";
            return url;
        } catch (IOException e) {
            throw new UncheckedIOException("Không bật được web server cho thư mục webapp/", e);
        }
    }

    public static synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
            url = null;
        }
    }

    private static String contentType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (name.endsWith(".svg")) return "image/svg+xml";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
        if (name.endsWith(".webp")) return "image/webp";
        if (name.endsWith(".json")) return "application/json; charset=utf-8";
        return "application/octet-stream";
    }
}
