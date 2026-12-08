package com.book2me.frontend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.Servlet;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JspFrontendSmokeTest {
    @TempDir
    Path tempDirectory;

    private Tomcat tomcat;
    private HttpServer backend;
    private int port;
    private String previousBackendUrl;
    private final AtomicReference<String> proxiedBody = new AtomicReference<>();

    @BeforeEach
    void startTomcat() throws Exception {
        previousBackendUrl = System.getProperty("book2me.backend.url");
        backend = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        backend.createContext("/api/auth/login", exchange -> {
            proxiedBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] body = "{\"message\":\"proxied\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(201, body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        backend.start();
        System.setProperty("book2me.backend.url", "http://127.0.0.1:" + backend.getAddress().getPort());

        tomcat = new Tomcat();
        tomcat.setBaseDir(tempDirectory.toString());
        tomcat.setPort(0);
        tomcat.getConnector().setProperty("address", "127.0.0.1");

        Path webapp = Path.of("src/main/webapp").toAbsolutePath();
        Context context = tomcat.addWebapp("", webapp.toString());
        context.setParentClassLoader(getClass().getClassLoader());
        register(context, "PortalServlet", new PortalServlet(), "/portal");
        register(context, "ApiProxyServlet", new ApiProxyServlet(), "/api/*");

        tomcat.start();
        port = tomcat.getConnector().getLocalPort();
    }

    @AfterEach
    void stopTomcat() throws Exception {
        if (tomcat != null) {
            tomcat.stop();
            tomcat.destroy();
        }
        if (backend != null) {
            backend.stop(0);
        }
        if (previousBackendUrl == null) {
            System.clearProperty("book2me.backend.url");
        } else {
            System.setProperty("book2me.backend.url", previousBackendUrl);
        }
    }

    @Test
    void rendersThePortalAndServesItsAssets() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> page = client.send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, page.statusCode());
        assertTrue(page.body().contains("data-screen-view=\"landing\""));
        assertTrue(page.body().contains("data-screen-view=\"customer\""));
        assertTrue(page.body().contains(">Check-in/out</label>"));
        assertTrue(page.body().contains("id=\"checking-availability\""));
        assertTrue(page.body().contains("id=\"available-items-list\""));
        assertTrue(page.body().contains("id=\"available-item-template\""));
        assertTrue(page.body().contains("id=\"booking-empty-state\""));
        assertTrue(page.body().contains("data-profile-editing=\"false\""));
        assertTrue(page.body().contains("♙"));
        assertTrue(page.body().contains("readonly aria-readonly=\"true\""));
        assertTrue(page.body().contains("data-screen-view=\"staff\""));
        assertTrue(page.body().contains("data-screen-view=\"admin\""));
        assertTrue(page.body().contains("value=\"Super Real Twins\""));
        assertTrue(page.body().contains("value=\"Super Real King\""));
        assertTrue(page.body().contains("value=\"Suite\""));
        assertTrue(page.body().contains("value=\"Family Room\""));
        assertTrue(page.body().contains("40 rooms across four types"));
        assertTrue(page.body().contains("/assets/js/app.js"));

        HttpResponse<String> stylesheet = client.send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/assets/css/portal.css")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, stylesheet.statusCode());

        HttpResponse<String> script = client.send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/assets/js/app.js")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, script.statusCode());
        assertTrue(script.body().contains("const apiUrl"));

        HttpResponse<byte[]> logo = client.send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/assets/images/Logo.png")).GET().build(),
                HttpResponse.BodyHandlers.ofByteArray());
        assertEquals(200, logo.statusCode());
        assertTrue(logo.body().length > 0);

        String login = "{\"userName\":\"guest@example.test\",\"userPassword\":\"pass\"}";
        HttpResponse<String> proxy = client.send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/auth/login"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(login))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(201, proxy.statusCode());
        assertEquals("{\"message\":\"proxied\"}", proxy.body());
        assertEquals(login, proxiedBody.get());
    }

    private static void register(Context context, String name, Servlet servlet, String mapping) {
        Tomcat.addServlet(context, name, servlet);
        context.addServletMappingDecoded(mapping, name);
    }
}
