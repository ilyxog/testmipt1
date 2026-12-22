import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class HttpFileDownloader {
    public static long download(String url, Path target) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build()) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<InputStream> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofInputStream());

            try (InputStream input = response.body()) {
                if (response.statusCode() != 200) {
                    return -1;
                }

                Path parent = target.getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }

                try (OutputStream output = Files.newOutputStream(target)) {
                    return input.transferTo(output);
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        var server = com.sun.net.httpserver.HttpServer.create(
                new java.net.InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/data.bin", exchange -> {
            byte[] data = new byte[128 * 1024];
            exchange.sendResponseHeaders(200, data.length);
            try (var output = exchange.getResponseBody()) {
                output.write(data);
            }
        });
        server.createContext("/missing", exchange -> {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        });
        server.start();

        Path target = Path.of("downloads", "data.bin");
        Path missingTarget = Path.of("downloads", "missing.bin");
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            System.out.println("200 -> скачано байт: " + download(base + "/data.bin", target));
            long result404 = download(base + "/missing", missingTarget);
            System.out.println("404 -> " + result404 + ", файл создан: " + Files.exists(missingTarget));
        } finally {
            Files.deleteIfExists(target);
            Files.deleteIfExists(missingTarget);
            server.stop(0);
        }
    }
}
