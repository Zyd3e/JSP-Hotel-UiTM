package com.book2me;

import com.sun.net.httpserver.HttpExchange;
import java.util.Map;

/** Routes room, hall, and booking requests. */
final class BookingHandler {
    private final ApiHandler api;
    BookingHandler(ApiHandler api) { this.api = api; }

    Object handle(String path, String method, String[] parts, HttpExchange x, Map<String, Object> in) {
        if (path.equals("/api/assets/all") && method.equals("GET")) return ApiHandler.ok(api.customerAvailabilityDA.allAssets());
        if (path.equals("/api/bookings/check-availability") && method.equals("GET")) return api.availability(x);
        if (path.equals("/api/bookings/create") && method.equals("POST")) return api.createBooking(in);
        if (path.equals("/api/bookings/all") && method.equals("GET")) return ApiHandler.ok(api.joinBookings());
        if (parts.length == 5 && parts[1].equals("api") && parts[2].equals("bookings")) {
            String id = parts[3];
            if (method.equals("GET") && parts[3].equals("customer")) return api.customerBookings(parts[4]);
            if (method.equals("POST") && parts[4].equals("cancel")) return api.cancelCustomerBooking(id, in);
            if (parts[4].equals("status") && method.equals("PATCH")) return api.bookingStatus(id, in);
            if (parts[4].equals("date") && method.equals("PATCH")) return api.bookingDate(id, in);
        }
        if (parts.length == 4 && parts[1].equals("api") && parts[2].equals("bookings") && method.equals("GET"))
            return api.customerBookings(parts[3]);
        return null;
    }
}
