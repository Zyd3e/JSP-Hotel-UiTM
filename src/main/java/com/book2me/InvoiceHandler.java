package com.book2me;

import com.sun.net.httpserver.HttpExchange;
import java.util.Map;

/** Routes invoice listing and PDF download requests. */
final class InvoiceHandler {
    private final ApiHandler api;
    InvoiceHandler(ApiHandler api) { this.api = api; }

    Object handle(String path, String method, String[] parts, HttpExchange x, Map<String, Object> in) throws java.io.IOException {
        if (path.equals("/api/invoices/all") && method.equals("GET")) return ApiHandler.ok(api.db.all("invoices"));
        if (parts.length == 5 && parts[1].equals("api") && parts[2].equals("invoices")) {
            if (method.equals("GET") && parts[3].equals("customer")) return api.customerInvoices(parts[4]);
            if (parts[4].equals("download") && method.equals("GET")) return api.invoicePdf(x, parts[3]);
        }
        if (parts.length == 4 && parts[1].equals("api") && parts[2].equals("invoices") && method.equals("GET"))
            return api.customerInvoices(parts[3]);
        return null;
    }
}
