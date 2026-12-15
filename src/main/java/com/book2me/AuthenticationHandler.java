package com.book2me;

import com.sun.net.httpserver.HttpExchange;
import java.util.Map;

/** Routes registration and login requests. */
final class AuthenticationHandler {
    private final ApiHandler api;
    AuthenticationHandler(ApiHandler api) { this.api = api; }

    Object handle(String path, String method, String[] parts, HttpExchange x, Map<String, Object> in) {
        if (path.equals("/api/auth/register") && method.equals("POST")) return api.register(in);
        if (path.equals("/api/auth/login") && method.equals("POST")) return api.login(in);
        return null;
    }
}
