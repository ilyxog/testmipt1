import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class EndpointHealthChecker {
    public static void checkAll(List<String> urls, Path logFile) throws IOException, InterruptedException {
        List<String> results = new ArrayList<>();

        try (HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build()) {
            for (String url : urls) {
                String result;
                try {
                    HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                            .timeout(Duration.ofSeconds(3))
                            .GET()
                            .build();

                    HttpResponse<Void> response = client.send(
                            request,
                            HttpResponse.BodyHandlers.discarding());

                    int statusCode = response.statusCode();
                    if (statusCode >= 200 && statusCode <= 299) {
                        result = "UP (" + statusCode + ")";
                    } else {
                        result = "DOWN (" + statusCode + ")";
                    }
                } catch (HttpTimeoutException e) {
                    result = "TIMEOUT";
                } catch (IOException e) {
                    result = "ERROR";
                }

                results.add(url + " -> " + result);
            }
        }

        Path parent = logFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Files.write(logFile, results, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public static void main(String[] args) throws Exception {
        var server = com.sun.net.httpserver.HttpServer.create(
                new java.net.InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/ok", exchange -> {
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
        server.createContext("/fail", exchange -> {
            exchange.sendResponseHeaders(503, -1);
            exchange.close();
        });
        server.createContext("/slow", exchange -> {
            try {
                Thread.sleep(4000);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            exchange.close();
        });
        server.start();

        int closedPort;
        try (var temporaryServer = new java.net.ServerSocket(0)) {
            closedPort = temporaryServer.getLocalPort();
        }

        Path log = Path.of("logs", "health.log");
        try {
            int port = server.getAddress().getPort();
            List<String> urls = List.of(
                    "http://127.0.0.1:" + port + "/ok",
                    "http://127.0.0.1:" + port + "/fail",
                    "http://127.0.0.1:" + port + "/slow",
                    "http://127.0.0.1:" + closedPort + "/down");

            checkAll(urls, log);
            if (Files.exists(log)) {
                System.out.println(Files.readString(log, StandardCharsets.UTF_8));
            }
        } finally {
            Files.deleteIfExists(log);
            server.stop(0);
        }
    }
}
