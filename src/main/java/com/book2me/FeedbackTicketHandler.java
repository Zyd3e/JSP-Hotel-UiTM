package com.book2me;

import com.sun.net.httpserver.HttpExchange;
import java.util.Map;

/** Routes customer feedback and support ticket requests. */
final class FeedbackTicketHandler {
    private final ApiHandler api;
    FeedbackTicketHandler(ApiHandler api) { this.api = api; }

    Object handle(String path, String method, String[] parts, HttpExchange x, Map<String, Object> in) {
        if (path.equals("/api/feedback/submit") && method.equals("POST")) return api.feedback(in);
        if (path.equals("/api/feedback/all") && method.equals("GET")) return ApiHandler.ok(api.customerFeedbackDA.newestFirst());
        if (path.equals("/api/tickets/create") && method.equals("POST")) return api.createTicket(in);
        if (path.equals("/api/tickets/all") && method.equals("GET")) return ApiHandler.ok(ApiHandler.reversed(api.db.all("tickets")));
        if (parts.length == 5 && parts[1].equals("api") && parts[2].equals("tickets") && parts[4].equals("status") && method.equals("PATCH"))
            return api.ticketStatus(parts[3], in);
        return null;
    }
}
