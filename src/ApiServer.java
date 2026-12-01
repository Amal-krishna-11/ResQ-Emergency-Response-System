import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.OutputStream;
import java.io.IOException;

public class ApiServer {
    public static void main(String[] args) throws IOException {
        String portEnv = System.getenv("PORT");
        int port = (portEnv != null && !portEnv.isEmpty())
            ? Integer.parseInt(portEnv) : 8080;

        HttpServer server = HttpServer.create(
            new InetSocketAddress(port), 0);

        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (!path.equals("/") && !path.equals("/ambulance-map.html")) {
                byte[] notFound = "Not Found".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(404, notFound.length);
                try (OutputStream output = exchange.getResponseBody()) {
                    output.write(notFound);
                }
                return;
            }

            Path htmlPath = Path.of("web", "ambulance-map.html");
            byte[] htmlBytes = Files.readAllBytes(htmlPath);
            exchange.getResponseHeaders().set(
                "Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, htmlBytes.length);
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(htmlBytes);
            }
        });

        server.createContext("/api/health", exchange -> {
            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods", "GET, OPTIONS");

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                byte[] error = "GET required".getBytes(
                    StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(405, error.length);

                try (OutputStream output = exchange.getResponseBody()) {
                    output.write(error);
                }
                return;
            }

            byte[] bytes =
                "{\"status\":\"Java backend connected\"}"
                .getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);

            try (OutputStream output = exchange.getResponseBody()) {
                output.write(bytes);
            }
        });

        server.createContext("/api/accidents", AccidentApi::handle);
        server.start();

        System.out.println("==================================");
        System.out.println(" RESQ JAVA BACKEND RUNNING ON PORT " + port);
        System.out.println("==================================");
    }
}