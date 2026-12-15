package com.book2me;

import com.sun.net.httpserver.HttpExchange;
import java.util.Map;

/** Routes staff directory and work schedule requests. */
final class ScheduleStaffHandler {
    private final ApiHandler api;
    ScheduleStaffHandler(ApiHandler api) { this.api = api; }

    Object handle(String path, String method, String[] parts, HttpExchange x, Map<String, Object> in) {
        if (path.equals("/api/schedule/all") && method.equals("GET")) return ApiHandler.ok(ApiHandler.reversed(api.db.all("schedules")));
        if (path.equals("/api/schedule/create") && method.equals("POST")) return api.createSchedule(in);
        if (path.equals("/api/staff/all") && method.equals("GET")) return ApiHandler.ok(api.staffJoined());
        if (path.equals("/api/staff/create") && method.equals("POST")) return api.createStaff(in);
        if (parts.length == 5 && parts[1].equals("api") && parts[2].equals("schedule") && parts[3].equals("staff") && method.equals("GET"))
            return api.filterReverse("schedules", "staffID", parts[4]);
        if (parts.length == 4 && parts[1].equals("api")) {
            String group = parts[2], id = parts[3];
            if (group.equals("schedule") && method.equals("GET")) return api.filterReverse("schedules", "staffID", id);
            if (group.equals("staff") && method.equals("DELETE")) return api.deleteStaff(id);
            if (group.equals("staff") && method.equals("PUT")) return api.updateStaff(id, in);
            if (group.equals("schedule") && method.equals("DELETE")) { api.db.delete("schedules", id); return ApiHandler.message("Schedule shift deleted"); }
            if (group.equals("schedule") && method.equals("PATCH")) return api.updateSchedule(id, in);
        }
        if (parts.length == 4 && parts[1].equals("api") && parts[2].equals("customer") && method.equals("PATCH"))
            return api.updateCustomer(parts[3], in);
        return null;
    }
}
