package com.book2me;

import com.sun.net.httpserver.HttpExchange;
import java.util.Map;

/** Routes staff attendance and leave requests. */
final class AttendanceLeaveHandler {
    private final ApiHandler api;
    AttendanceLeaveHandler(ApiHandler api) { this.api = api; }

    Object handle(String path, String method, String[] parts, HttpExchange x, Map<String, Object> in) {
        if (path.equals("/api/attendance/clock") && method.equals("POST")) return api.clock(in);
        if (path.equals("/api/attendance/all") && method.equals("GET")) return ApiHandler.ok(ApiHandler.reversed(api.db.all("attendance")));
        if (path.equals("/api/attendance/manual") && method.equals("POST")) return api.manualAttendance(in);
        if (path.equals("/api/leave/apply") && method.equals("POST")) return api.applyLeave(in);
        if (path.equals("/api/leave/all") && method.equals("GET")) return ApiHandler.ok(ApiHandler.reversed(api.db.all("leaves")));
        if (parts.length == 5 && parts[1].equals("api")) {
            if (method.equals("GET") && parts[2].equals("attendance") && parts[3].equals("staff")) return api.filterReverse("attendance", "staffID", parts[4]);
            if (method.equals("GET") && parts[2].equals("leave") && parts[3].equals("staff")) return api.filterReverse("leaves", "staffID", parts[4]);
            if (parts[2].equals("attendance") && parts[4].equals("status") && method.equals("PATCH")) return api.attendanceStatus(parts[3], in);
            if (parts[2].equals("leave") && parts[4].equals("approve") && method.equals("PATCH")) return api.decideLeave(parts[3], in);
        }
        if (parts.length == 4 && parts[1].equals("api")) {
            if (parts[2].equals("attendance") && method.equals("GET")) return api.filterReverse("attendance", "staffID", parts[3]);
            if (parts[2].equals("leave") && method.equals("GET")) return api.filterReverse("leaves", "staffID", parts[3]);
        }
        return null;
    }
}
