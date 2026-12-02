package com.book2me.frontend;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Properties;

final class BackendApiClient {
    private static final System.Logger LOGGER = System.getLogger(BackendApiClient.class.getName());
    private final String backendUrl;
    private final HttpClient httpClient;

    BackendApiClient() throws IOException {
        backendUrl = loadBackendUrl();
        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    HttpResponse<byte[]> forward(HttpServletRequest request) throws IOException, InterruptedException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String query = request.getQueryString();
        URI target = URI.create(backendUrl + path + (query == null ? "" : "?" + query));
        String method = request.getMethod();
        HttpRequest.BodyPublisher body = method.equals("GET") || method.equals("HEAD")
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofByteArray(request.getInputStream().readAllBytes());

        HttpRequest.Builder outgoing = HttpRequest.newBuilder(target)
                .timeout(Duration.ofSeconds(30))
                .method(method, body);
        copyRequestHeader(request, outgoing, "Accept");
        copyRequestHeader(request, outgoing, "Content-Type");
        copyRequestHeader(request, outgoing, "Authorization");
        return httpClient.send(outgoing.build(), HttpResponse.BodyHandlers.ofByteArray());
    }

    private static void copyRequestHeader(
            HttpServletRequest request, HttpRequest.Builder outgoing, String name) {
        String value = request.getHeader(name);
        if (value != null) {
            outgoing.header(name, value);
        }
    }

    private static String loadBackendUrl() throws IOException {
        Properties properties = new Properties();
        try (InputStream input = BackendApiClient.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new IOException("Missing application.properties");
            }
            properties.load(input);
        }

        String configured = System.getProperty("book2me.backend.url");
        if (configured == null || configured.isBlank()) {
            configured = System.getenv("BOOK2ME_BACKEND_URL");
        }
        if (configured == null || configured.isBlank()) {
            configured = properties.getProperty("backend.url");
        }
        if (configured == null || configured.isBlank()) {
            throw new IOException("No backend.url is configured");
        }

        String normalized = configured.trim().replaceAll("/+$", "");
        URI uri = URI.create(normalized);
        if ((!"http".equals(uri.getScheme()) && !"https".equals(uri.getScheme()))
                || uri.getHost() == null || uri.getRawQuery() != null || uri.getRawFragment() != null) {
            LOGGER.log(System.Logger.Level.ERROR, "Invalid backend.url configured");
            throw new IOException("backend.url must be an HTTP(S) base URL");
        }
        return normalized;
    }
}
