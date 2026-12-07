package com.book2me;

import com.fasterxml.jackson.core.type.TypeReference;
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.URLDecoder;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.*;

final class ApiHandler implements HttpHandler {
    private static final TypeReference<LinkedHashMap<String, Object>> MAP_TYPE =
            new TypeReference<LinkedHashMap<String, Object>>() {};
    private final JsonStore db;

    ApiHandler(JsonStore db) { this.db = db; }

    @Override public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,PATCH,DELETE,OPTIONS");
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        try {
            String path = URLDecoder.decode(exchange.getRequestURI().getPath(), StandardCharsets.UTF_8.name());
            if (!path.startsWith("/api/")) {
                serveStatic(exchange, path);
                return;
            }
            Object body = readBody(exchange);
            Map<String, Object> input = body instanceof Map ? cast(body) : new LinkedHashMap<>();
            Object result = route(exchange, path, input);
            if (result == null) return;
            sendJson(exchange, (Integer) ((Object[]) result)[0], ((Object[]) result)[1]);
        } catch (HttpError e) {
            sendJson(exchange, e.status, JsonStore.map("error", e.getMessage()));
        } catch (Exception e) {
            sendJson(exchange, 500, JsonStore.map("error", e.getMessage() == null ? "Internal Server Error" : e.getMessage()));
        }
    }

    private Object route(HttpExchange x, String path, Map<String, Object> in) throws Exception {
        String method = x.getRequestMethod().toUpperCase(Locale.ROOT);
        List<Map<String, Object>> rows;
        Map<String, Object> row;
        String[] parts = path.split("/");
        if (path.equals("/api/auth/register") && method.equals("POST")) return register(in);
        if (path.equals("/api/auth/login") && method.equals("POST")) return login(in);
        if (path.equals("/api/assets/all") && method.equals("GET"))
            return ok(JsonStore.map("rooms", db.all("rooms"), "halls", db.all("halls")));
        if (path.equals("/api/bookings/check-availability") && method.equals("GET")) return availability(x);
        if (path.equals("/api/bookings/create") && method.equals("POST")) return createBooking(in);
        if (path.equals("/api/bookings/all") && method.equals("GET")) return ok(joinBookings());
        if (path.equals("/api/payments/create") && method.equals("POST")) return createPayment(in);
        if (path.equals("/api/payments/all") && method.equals("GET")) return ok(allPayments());
        if (path.equals("/api/attendance/clock") && method.equals("POST")) return clock(in);
        if (path.equals("/api/attendance/all") && method.equals("GET")) return ok(reversed(db.all("attendance")));
        if (path.equals("/api/attendance/manual") && method.equals("POST")) return manualAttendance(in);
        if (path.equals("/api/leave/apply") && method.equals("POST")) return applyLeave(in);
        if (path.equals("/api/leave/all") && method.equals("GET")) return ok(reversed(db.all("leaves")));
        if (path.equals("/api/feedback/submit") && method.equals("POST")) return feedback(in);
        if (path.equals("/api/feedback/all") && method.equals("GET")) return ok(reversed(db.all("feedbacks")));
        if (path.equals("/api/tickets/create") && method.equals("POST")) return createTicket(in);
        if (path.equals("/api/tickets/all") && method.equals("GET")) return ok(reversed(db.all("tickets")));
        if (path.equals("/api/schedule/all") && method.equals("GET")) return ok(reversed(db.all("schedules")));
        if (path.equals("/api/schedule/create") && method.equals("POST")) return createSchedule(in);
        if (path.equals("/api/staff/all") && method.equals("GET")) return ok(staffJoined());
        if (path.equals("/api/staff/create") && method.equals("POST")) return createStaff(in);
        if (path.equals("/api/invoices/all") && method.equals("GET")) return ok(db.all("invoices"));

        if (parts.length == 5 && parts[1].equals("api")) {
            String id = parts[3];
            if (method.equals("GET") && parts[2].equals("bookings") && parts[3].equals("customer")) return customerBookings(parts[4]);
            if (method.equals("GET") && parts[2].equals("payments") && parts[3].equals("customer")) return customerPayments(parts[4]);
            if (method.equals("POST") && parts[2].equals("bookings") && parts[4].equals("cancel"))
                return cancelCustomerBooking(id, in);
            if (method.equals("GET") && parts[2].equals("attendance") && parts[3].equals("staff"))
                return filterReverse("attendance", "staffID", parts[4]);
            if (method.equals("GET") && parts[2].equals("leave") && parts[3].equals("staff"))
                return filterReverse("leaves", "staffID", parts[4]);
            if (method.equals("GET") && parts[2].equals("schedule") && parts[3].equals("staff"))
                return filterReverse("schedules", "staffID", parts[4]);
            if (method.equals("GET") && parts[2].equals("invoices") && parts[3].equals("customer"))
                return customerInvoices(parts[4]);
            if (parts[2].equals("bookings") && parts[4].equals("status") && method.equals("PATCH")) return bookingStatus(id, in);
            if (parts[2].equals("bookings") && parts[4].equals("date") && method.equals("PATCH")) return bookingDate(id, in);
            if (parts[2].equals("payments") && parts[4].equals("verify") && method.equals("PATCH")) return verifyPayment(id, in);
            if (parts[2].equals("attendance") && parts[4].equals("status") && method.equals("PATCH")) return attendanceStatus(id, in);
            if (parts[2].equals("leave") && parts[4].equals("approve") && method.equals("PATCH")) return decideLeave(id, in);
            if (parts[2].equals("tickets") && parts[4].equals("status") && method.equals("PATCH")) return ticketStatus(id, in);
            if (parts[2].equals("invoices") && parts[4].equals("download") && method.equals("GET")) return invoicePdf(x, id);
        }
        if (parts.length == 4 && parts[1].equals("api")) {
            String group = parts[2], id = parts[3];
            if (group.equals("bookings") && method.equals("GET")) return customerBookings(id);
            if (group.equals("payments") && method.equals("GET")) return customerPayments(id);
            if (group.equals("attendance") && method.equals("GET")) return filterReverse("attendance", "staffID", id);
            if (group.equals("leave") && method.equals("GET")) return filterReverse("leaves", "staffID", id);
            if (group.equals("schedule") && method.equals("GET")) return filterReverse("schedules", "staffID", id);
            if (group.equals("invoices") && method.equals("GET")) return customerInvoices(id);
            if (group.equals("staff") && method.equals("DELETE")) return deleteStaff(id);
            if (group.equals("staff") && method.equals("PUT")) return updateStaff(id, in);
            if (group.equals("schedule") && method.equals("DELETE")) { db.delete("schedules", id); return message("Schedule shift deleted"); }
            if (group.equals("schedule") && method.equals("PATCH")) return updateSchedule(id, in);
            if (group.equals("customer") && method.equals("PATCH")) return updateCustomer(id, in);
        }
        throw new HttpError(404, "Not Found");
    }

    private Object register(Map<String, Object> in) {
        String username = text(in, "userName"), password = text(in, "userPassword");
        String name = text(in, "custName"), phone = text(in, "custPhone"), email = text(in, "custEmail");
        if (blank(username) || blank(password) || blank(name) || blank(phone) || blank(email))
            throw new HttpError(400, "Incomplete Information");
        List<Map<String, Object>> logins = db.all("logins"), customers = db.all("customers");
        for (Map<String, Object> l : logins) if (eqIgnoreCase(l.get("userName"), username))
            throw new HttpError(400, "Username already registered");
        for (Map<String, Object> c : customers) if (eqIgnoreCase(c.get("custEmail"), email))
            throw new HttpError(400, "Email Already Registered");
        Map<String, Object> login = JsonStore.map("userID", next("U", logins), "userName", username,
                "userPassword", password, "userRole", "customer");
        Map<String, Object> customer = JsonStore.map("custID", next("C", customers), "custName", name,
                "custPhone", phone, "custEmail", email, "userID", login.get("userID"));
        db.add("logins", login, "userID"); db.add("customers", customer, "custID");
        return created(JsonStore.map("message", "Registration successful!", "user",
                JsonStore.map("userID", login.get("userID"), "userName", username, "userRole", "customer"), "profile", customer));
    }

    private Object login(Map<String, Object> in) {
        String username = text(in, "userName"), password = text(in, "userPassword");
        if (blank(username) || blank(password)) throw new HttpError(400, "Incomplete Information");
        Map<String, Object> found = null;
        for (Map<String, Object> l : db.all("logins"))
            if (eqIgnoreCase(l.get("userName"), username) && Objects.equals(l.get("userPassword"), password)) { found = l; break; }
        if (found == null) throw new HttpError(401, "Invalid Credentials");
        String role = text(found, "userRole"), userId = text(found, "userID");
        String collection = "customer".equals(role) ? "customers" : ("staff".equals(role) ? "staff" : "admins");
        String key = "customer".equals(role) ? "custID" : ("staff".equals(role) ? "staffID" : "adminID");
        Map<String, Object> profile = null;
        for (Map<String, Object> candidate : db.all(collection))
            if (Objects.equals(candidate.get("userID"), userId)) { profile = candidate; break; }
        return ok(JsonStore.map("message", "Login successful",
                "user", JsonStore.map("userID", userId, "userName", found.get("userName"), "userRole", role), "profile", profile));
    }

    private Object availability(HttpExchange x) {
        Map<String, String> q = query(x);
        String type = q.get("type"), start = q.get("date"), end = q.get("checkOutDate");
        if (blank(type) || blank(start)) throw new HttpError(400, "Type (room/hall) and Date are required");
        if (blank(end)) end = defaultEnd(start, "room".equals(type));
        Set<String> clash = new HashSet<>();
        for (Map<String, Object> b : db.all("bookings")) {
            if (!Objects.equals(b.get("bookType"), type) || "cancelled".equals(b.get("bookStatus"))) continue;
            String bs = text(b, "bookDate"), be = text(b, "checkOutDate");
            if (blank(be)) be = defaultEnd(bs, "room".equals(type));
            if (overlaps(type, start, end, bs, be)) clash.add(text(b, "itemId"));
        }
        List<Map<String, Object>> available = new ArrayList<>();
        String collection = "room".equals(type) ? "rooms" : "halls";
        String idKey = "room".equals(type) ? "roomID" : "hallID";
        for (Map<String, Object> item : db.all(collection)) {
            Map<String, Object> c = copy(item); c.put("isAvailable", !clash.contains(text(item, idKey))); available.add(c);
        }
        return ok(JsonStore.map("available", available));
    }

    private Object createBooking(Map<String, Object> in) {
        String cust = text(in, "custID"), date = text(in, "bookDate"), out = text(in, "checkOutDate");
        String inTime = text(in, "checkInTime"), outTime = text(in, "checkOutTime");
        String type = text(in, "bookType"), item = text(in, "itemId"), itemName = text(in, "itemName");
        Object rate = in.get("rate");
        if (blank(cust) || blank(date) || blank(inTime) || blank(outTime) || blank(type) || blank(item)
                || rate == null || blank(itemName) || number(rate) == 0)
            throw new HttpError(400, "Missing booking parameters");
        if (blank(out)) out = defaultEnd(date, "room".equals(type));
        for (Map<String, Object> b : db.all("bookings")) {
            if (!Objects.equals(b.get("bookType"), type) || !Objects.equals(b.get("itemId"), item)
                    || "cancelled".equals(b.get("bookStatus"))) continue;
            String bs = text(b, "bookDate"), be = text(b, "checkOutDate");
            if (blank(be)) be = defaultEnd(bs, "room".equals(type));
            if (overlaps(type, date, out, bs, be))
                throw new HttpError(400, "This item is already booked during your selected duration");
        }
        double amount = number(rate);
        Map<String, Object> b = JsonStore.map("bookID", next("B", db.all("bookings")), "bookDate", date,
                "checkOutDate", out, "checkInTime", inTime, "checkOutTime", outTime,
                "CheckInTime", inTime, "CheckOutTime", outTime, "bookStatus", "pending_payment",
                "bookType", type, "rate", amount, "totalPrice", amount, "custID", cust,
                "itemId", item, "itemName", itemName, "createdAt", LocalDateTime.now().toString());
        db.add("bookings", b, "bookID");
        return created(JsonStore.map("message", "Booking completed successfully!", "booking", b));
    }

    private Object customerBookings(String cust) {
        List<Map<String, Object>> found = new ArrayList<>();
        for (Map<String, Object> b : db.all("bookings")) if (Objects.equals(b.get("custID"), cust)) found.add(b);
        return ok(withBookingDisplayStatuses(found));
    }

    private List<Map<String, Object>> joinBookings() {
        List<Map<String, Object>> customers = db.all("customers"), result = new ArrayList<>();
        Map<String, Map<String, Object>> index = index(customers, "custID");
        for (Map<String, Object> b : db.all("bookings")) {
            Map<String, Object> c = index.get(text(b, "custID")), copy = copy(b);
            copy.put("customerName", c == null ? "Anonymous Room Guest" : c.get("custName"));
            copy.put("customerEmail", c == null ? "" : c.get("custEmail"));
            copy.put("customerPhone", c == null ? "" : c.get("custPhone")); result.add(copy);
        }
        return withBookingDisplayStatuses(result);
    }

    private List<Map<String, Object>> withBookingDisplayStatuses(List<Map<String, Object>> bookings) {
        Map<String, List<String>> paymentStatuses = new HashMap<>();
        for (Map<String, Object> payment : db.all("payments")) {
            paymentStatuses.computeIfAbsent(text(payment, "bookID"), ignored -> new ArrayList<>())
                    .add(text(payment, "paymentStatus"));
        }
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kuala_Lumpur"));
        for (Map<String, Object> booking : bookings) {
            booking.put("displayStatus", bookingDisplayStatus(booking,
                    paymentStatuses.getOrDefault(text(booking, "bookID"), Collections.emptyList()), today));
        }
        return reversed(bookings);
    }

    static String bookingDisplayStatus(Map<String, Object> booking, List<String> paymentStatuses, LocalDate today) {
        String status = text(booking, "bookStatus");
        String cancellationReason = text(booking, "cancellationReason");
        if ("cancelled".equals(status) || "timed_out".equals(status)) {
            if ("timeout".equals(cancellationReason) || paymentStatuses.contains("timeout")) return "timed_out";
            if (paymentStatuses.contains("refunded")) return "cancelled_refunded";
            if (paymentStatuses.contains("forfeited")) return "cancelled_no_refund";
            if ("admin".equals(cancellationReason)) return "cancelled_admin";
            if ("customer".equals(cancellationReason)
                    && Collections.disjoint(paymentStatuses, Arrays.asList("verified", "refunded", "forfeited"))) {
                return "cancelled_unpaid";
            }
            if ("customer".equals(cancellationReason)) return "cancelled_customer";
            return "cancelled_legacy";
        }
        if ("verified".equals(status) || "paid".equals(status)) {
            String checkOutDate = text(booking, "checkOutDate");
            if (blank(checkOutDate)) checkOutDate = text(booking, "bookDate");
            try {
                if (LocalDate.parse(checkOutDate).isBefore(today)) return "completed";
            } catch (RuntimeException ignored) {
                return status;
            }
            return "confirmed";
        }
        return status;
    }

    private Object bookingStatus(String id, Map<String, Object> in) {
        String status = text(in, "status");
        if (blank(status)) throw new HttpError(400, "Status is required");
        Map<String, Object> b = db.find("bookings", "bookID", id);
        if (b == null) throw new HttpError(404, "Booking not found");
        String end = text(b, "checkOutDate"); if (blank(end)) end = text(b, "bookDate");
        if ("cancelled".equals(status) && end.compareTo(LocalDate.now().toString()) < 0)
            throw new HttpError(400, "Cannot cancel a past booking");
        b.put("bookStatus", status);
        if ("cancelled".equals(status)) {
            String reason = text(in, "cancellationReason");
            if (blank(reason)) reason = "admin";
            if (!Arrays.asList("admin", "timeout").contains(reason))
                throw new HttpError(400, "Cancellation reason must be admin or timeout");
            b.put("cancellationReason", reason);
        } else {
            b.put("cancellationReason", null);
        }
        db.save("bookings", b, "bookID");
        return message("Booking status updated");
    }

    private Object cancelCustomerBooking(String id, Map<String, Object> in) {
        String customerId = text(in, "custID");
        if (blank(customerId)) throw new HttpError(400, "Customer ID is required");
        Map<String, Object> result = db.cancelCustomerBooking(id, customerId,
                LocalDateTime.now(ZoneId.of("Asia/Kuala_Lumpur")));
        String outcome = text(result, "outcome");
        if ("not_found".equals(outcome)) throw new HttpError(404, "Booking not found");
        if ("forbidden".equals(outcome)) throw new HttpError(403, "This booking does not belong to your account");
        if ("already_cancelled".equals(outcome)) throw new HttpError(409, "This booking has already been cancelled");
        if ("past".equals(outcome)) throw new HttpError(400, "Cannot cancel a booking after its check-in time");
        result.put("message", "Booking cancelled");
        return ok(result);
    }

    private Object bookingDate(String id, Map<String, Object> in) {
        String start = text(in, "bookDate"), end = text(in, "checkOutDate");
        if (blank(start) || blank(end)) throw new HttpError(400, "Both bookDate and checkOutDate are required");
        Map<String, Object> b = db.find("bookings", "bookID", id);
        if (b == null) throw new HttpError(404, "Booking not found");
        if ("cancelled".equals(b.get("bookStatus")))
            throw new HttpError(409, "Cannot modify a cancelled booking");
        String oldEnd = text(b, "checkOutDate"); if (blank(oldEnd)) oldEnd = text(b, "bookDate");
        if (oldEnd.compareTo(LocalDate.now().toString()) < 0) throw new HttpError(400, "Cannot modify dates of a past booking");
        String type = text(b, "bookType");
        if ("room".equals(type) && end.compareTo(start) <= 0) throw new HttpError(400, "Room check-out date must be after the check-in date");
        if ("hall".equals(type) && !end.equals(start)) throw new HttpError(400, "Hall bookings must have the same start and end date");
        for (Map<String, Object> other : db.all("bookings")) {
            if (Objects.equals(other.get("bookID"), id) || !Objects.equals(other.get("bookType"), type)
                    || !Objects.equals(other.get("itemId"), b.get("itemId")) || "cancelled".equals(other.get("bookStatus"))) continue;
            String os = text(other, "bookDate"), oe = text(other, "checkOutDate"); if (blank(oe)) oe = defaultEnd(os, "room".equals(type));
            if (overlaps(type, start, end, os, oe))
                throw new HttpError(400, "The selected dates conflict with another booking for this asset");
        }
        b.put("bookDate", start); b.put("checkOutDate", end); db.save("bookings", b, "bookID");
        return message("Booking dates updated successfully");
    }

    private Object createPayment(Map<String, Object> in) {
        String bookId = text(in, "bookID"), method = text(in, "paymentMethod");
        if (blank(bookId) || blank(method)) throw new HttpError(400, "Booking ID and payment method are required");
        Map<String, Object> booking = db.find("bookings", "bookID", bookId);
        if (booking == null) throw new HttpError(404, "Booking not found");
        if (!"pending_payment".equals(booking.get("bookStatus")))
            throw new HttpError(409, "This booking is not awaiting payment");
        List<Map<String, Object>> payments = db.all("payments");
        for (Map<String, Object> p : payments) if (Objects.equals(p.get("bookID"), bookId) && !"rejected".equals(p.get("paymentStatus")))
            throw new HttpError(400, "A valid payment record is already in progress for this booking");
        booking.put("bookStatus", "verified");
        db.save("bookings", booking, "bookID");
        Map<String, Object> payment = JsonStore.map("paymentID", next("P", payments), "bookID", bookId,
                "paymentDate", LocalDate.now().toString(), "paymentStatus", "verified", "paymentMethod", method);
        db.add("payments", payment, "paymentID");
        List<Map<String, Object>> invoices = db.all("invoices"); boolean exists = false;
        for (Map<String, Object> inv : invoices) if (Objects.equals(inv.get("bookID"), bookId)) exists = true;
        if (!exists) {
            String invId = next("INV", invoices);
            db.add("invoices", JsonStore.map("invoiveID", invId, "invoiceID", invId,
                    "invoiceDate", LocalDate.now().toString(), "description", "Invoice for Booking " + bookId + " (" + method + ")",
                    "paymentMethod", method, "bookID", bookId), "invoiceID");
        }
        return created(JsonStore.map("message", "Payment completed and transaction auto-verified successfully!", "payment", payment));
    }

    private Object customerPayments(String cust) {
        Map<String, Map<String, Object>> bookings = index(db.all("bookings"), "bookID");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> p : db.all("payments")) {
            Map<String, Object> b = bookings.get(text(p, "bookID"));
            if (b == null || !Objects.equals(b.get("custID"), cust)) continue;
            Map<String, Object> c = copy(p);
            c.put("bookType", b.get("bookType")); c.put("itemName", b.get("itemName"));
            c.put("rate", b.get("rate")); c.put("bookDate", b.get("bookDate")); result.add(c);
        }
        return ok(reversed(result));
    }

    private List<Map<String, Object>> allPayments() {
        Map<String, Map<String, Object>> bookings = index(db.all("bookings"), "bookID");
        Map<String, Map<String, Object>> customers = index(db.all("customers"), "custID");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> p : db.all("payments")) {
            Map<String, Object> b = bookings.get(text(p, "bookID"));
            Map<String, Object> c = b == null ? null : customers.get(text(b, "custID"));
            Map<String, Object> out = copy(p);
            out.put("custName", c == null ? "Anonymous Room Guest" : c.get("custName"));
            out.put("bookingDate", b == null ? "N/A" : b.get("bookDate"));
            out.put("itemName", b == null ? "N/A" : b.get("itemName"));
            out.put("rate", b == null ? 0.0 : b.get("rate")); result.add(out);
        }
        return reversed(result);
    }

    private Object verifyPayment(String id, Map<String, Object> in) {
        String status = text(in, "status");
        if (!Arrays.asList("verified", "rejected").contains(status)) throw new HttpError(400, "Status must be verified or rejected");
        Map<String, Object> p = db.find("payments", "paymentID", id);
        if (p == null) throw new HttpError(404, "Payment record not found");
        if (Arrays.asList("refunded", "forfeited").contains(p.get("paymentStatus")))
            throw new HttpError(409, "A cancelled booking payment cannot be changed");
        Map<String, Object> b = db.find("bookings", "bookID", text(p, "bookID"));
        if (b != null && "cancelled".equals(b.get("bookStatus")))
            throw new HttpError(409, "A cancelled booking payment cannot be changed");
        p.put("paymentStatus", status); db.save("payments", p, "paymentID");
        if (b != null) { b.put("bookStatus", "verified".equals(status) ? "verified" : "pending_payment"); db.save("bookings", b, "bookID"); }
        return message("Payment decision evaluated: " + status);
    }

    private Object clock(Map<String, Object> in) {
        String staff = text(in, "staffID"), action = text(in, "action"), date = text(in, "currentDate"), time = text(in, "time");
        Object selfie = in.get("selfie");
        if (blank(staff) || blank(action) || blank(date) || blank(time)) throw new HttpError(400, "Incomplete Information");
        if ("in".equals(action) && (selfie == null || "".equals(selfie))) throw new HttpError(400, "[E3: Error \"Failed to upload the photo.\"] Capturing a live selfie is mandatory to clock in.");
        List<Map<String, Object>> attendance = db.all("attendance"); Map<String, Object> today = null;
        for (Map<String, Object> a : attendance) if (Objects.equals(a.get("staffID"), staff) && Objects.equals(a.get("attendDate"), date)) { today = a; break; }
        Map<String, Object> sm = db.find("staff", "staffID", staff); String name = sm == null ? "Unknown Staff" : text(sm, "staffName");
        if ("in".equals(action)) {
            if (today != null) throw new HttpError(400, "You are already clocked in for today!");
            int scheduled = -1;
            for (Map<String, Object> s : db.all("schedules")) if (Objects.equals(s.get("staffID"), staff) && Objects.equals(s.get("date"), date)) {
                try { scheduled = minutes(text(s, "startShift")); } catch (Exception ignored) {} break;
            }
            boolean late = false;
            try { late = minutes(time) > (scheduled < 0 ? 480 : scheduled); } catch (Exception ignored) {}
            Map<String, Object> rec = JsonStore.map("attendanceID", next("ATT", attendance), "checkInTime", time,
                    "checkInOut", "", "attendDate", date, "attendStatus", "present",
                    "absentReason", late ? "Late Clock-In" : null, "staffID", staff, "staffName", name, "selfie", selfie);
            db.add("attendance", rec, "attendanceID");
            Map<String, Object> response = JsonStore.map("message",
                    late ? "Late Clock-In recorded successfully!" : "Clock-in recorded successfully!", "record", rec);
            if (late) response.put("error", "Late Clock-In");
            return created(response);
        }
        if (today == null) throw new HttpError(400, "You must clock in first before clocking out!");
        if (!blank(text(today, "checkInOut"))) throw new HttpError(400, "You have already clocked out for today!");
        today.put("checkInOut", time); db.save("attendance", today, "attendanceID");
        return ok(JsonStore.map("message", "Clock-out recorded successfully!", "record", today));
    }

    private Object manualAttendance(Map<String, Object> in) {
        String staff = text(in, "staffID"), date = text(in, "attendDate"), status = text(in, "attendStatus");
        if (blank(staff) || blank(date) || blank(status))
            throw new HttpError(400, "Missing parameters. staffID, attendDate, and attendStatus are required");
        Map<String, Object> sm = db.find("staff", "staffID", staff);
        Map<String, Object> rec = JsonStore.map("attendanceID", next("ATT", db.all("attendance")),
                "checkInTime", in.getOrDefault("checkInTime", ""), "checkInOut", in.getOrDefault("checkInOut", ""),
                "attendDate", date, "attendStatus", status, "absentReason", in.get("absentReason"),
                "staffID", staff, "staffName", sm == null ? "Unknown Staff" : sm.get("staffName"));
        db.add("attendance", rec, "attendanceID");
        return created(JsonStore.map("message", "Custom attendance logged successfully!", "record", rec));
    }

    private Object attendanceStatus(String id, Map<String, Object> in) {
        String status = text(in, "attendStatus");
        if (!Arrays.asList("present", "absent").contains(status)) throw new HttpError(400, "attendStatus must be 'present' or 'absent'");
        Map<String, Object> row = null;
        for (Map<String, Object> a : db.all("attendance")) if (text(a, "attendanceID").equalsIgnoreCase(id)) { row = a; break; }
        if (row == null) throw new HttpError(404, "Attendance record not found");
        row.put("attendStatus", status); if ("present".equals(status)) row.put("absentReason", null);
        db.save("attendance", row, "attendanceID");
        return ok(JsonStore.map("message", "Attendance status updated to: " + status, "record", row));
    }

    private Object applyLeave(Map<String, Object> in) {
        String staff = text(in, "staffID"), type = text(in, "leaveType"), reason = text(in, "leaveReason");
        String start = first(text(in, "leaveStartDate"), text(in, "leaveDate"));
        String end = text(in, "leaveEndDate");
        if (blank(staff) || blank(type) || blank(reason) || blank(start)) throw new HttpError(400, "All leave application fields are required");
        Map<String, Object> sm = db.find("staff", "staffID", staff); String name = sm == null ? "Unknown Staff" : text(sm, "staffName");
        int duration = 1; String supplied = text(in, "leaveDuration");
        if (!blank(supplied)) try { duration = Integer.parseInt(supplied); } catch (Exception e) { throw new IllegalArgumentException("invalid literal for int() with base 10: '" + supplied + "'"); }
        if (blank(end)) end = blank(supplied) ? start : addDays(start, duration - 1);
        else try { duration = Math.max(1, (int) (LocalDate.parse(end).toEpochDay() - LocalDate.parse(start).toEpochDay() + 1)); } catch (Exception ignored) { duration = 1; }
        Map<String, Object> leave = JsonStore.map("leaveID", next("L", db.all("leaves")), "leaveDuration", duration,
                "leaveType", type, "leaveStatus", "pending", "leaveReason", reason, "leaveDate", start,
                "leaveStart", start, "leaveEnd", end, "staffID", staff, "staffName", name,
                "attachment", in.getOrDefault("attachment", ""));
        db.add("leaves", leave, "leaveID");
        return created(JsonStore.map("message", "Leave application submitted!", "leave", leave));
    }

    private Object decideLeave(String id, Map<String, Object> in) {
        String status = text(in, "status");
        if (!Arrays.asList("approved", "rejected").contains(status)) throw new HttpError(400, "Status must be approved or rejected");
        Map<String, Object> leave = db.find("leaves", "leaveID", id);
        if (leave == null) throw new HttpError(404, "Leave application not found");
        leave.put("leaveStatus", status); db.save("leaves", leave, "leaveID");
        if ("approved".equals(status)) {
            Map<String, Object> absence = JsonStore.map("attendanceID", next("ATT", db.all("attendance")),
                    "checkInTime", "", "checkInOut", "", "attendDate", leave.get("leaveDate"), "attendStatus", "absent",
                    "absentReason", "On approved Leave: " + leave.get("leaveType") + " (" + leave.get("leaveReason") + ")",
                    "staffID", leave.get("staffID"), "staffName", leave.get("staffName"));
            db.add("attendance", absence, "attendanceID");
        }
        return message("Leave application verified: " + status);
    }

    private Object feedback(Map<String, Object> in) {
        String review = text(in, "feedbackReview"), id = text(in, "bookID");
        if (blank(review)) throw new HttpError(400, "Review text is required!");
        if (blank(id)) throw new HttpError(400, "A valid Booking Reference (e.g. B001, B003) is strictly required to submit feedback!");
        String clean = id.trim().toUpperCase(Locale.ROOT);
        Map<String, Object> booking = null;
        for (Map<String, Object> b : db.all("bookings")) if (text(b, "bookID").equalsIgnoreCase(clean)) { booking = b; break; }
        if (booking == null) throw new HttpError(404, "Booking code '" + clean + "' not found. Please enter a valid booking code from your invoice/receipt.");
        for (Map<String, Object> f : db.all("feedbacks")) if (text(f, "bookID").equalsIgnoreCase(clean))
            throw new HttpError(400, "Booking code '" + clean + "' has already submitted feedback! (Rule: 1 Booking = 1 Review)");
        Map<String, Object> customer = db.find("customers", "custID", text(booking, "custID"));
        String name = first(text(in, "guestName"), customer == null ? "Verified Guest" : text(customer, "custName"));
        Map<String, Object> f = JsonStore.map("feedbackID", next("F", db.all("feedbacks")),
                "custID", first(text(booking, "custID"), first(text(in, "custID"), "GUEST")),
                "custName", name, "feedbackDate", LocalDate.now().toString(), "feedbackReview", review, "bookID", clean);
        db.add("feedbacks", f, "feedbackID");
        return created(JsonStore.map("message", "Feedback review submitted, thank you!", "feedback", f));
    }

    private Object createTicket(Map<String, Object> in) {
        String name = text(in, "guestName"), email = text(in, "guestEmail"), subject = text(in, "subject"), message = text(in, "message");
        if (blank(name) || blank(email) || blank(subject) || blank(message))
            throw new HttpError(400, "All ticket fields (Name, Email, Subject, Message) are required!");
        Map<String, Object> ticket = JsonStore.map("ticketID", next("T", db.all("tickets")),
                "custID", first(text(in, "custID"), "GUEST"), "guestName", name, "guestEmail", email,
                "subject", subject, "message", message, "status", "pending", "createdAt", LocalDate.now().toString());
        db.add("tickets", ticket, "ticketID");
        return created(JsonStore.map("message", "Support ticket opened successfully! Our training coordinators will look into it shortly.", "ticket", ticket));
    }

    private Object ticketStatus(String id, Map<String, Object> in) {
        String status = text(in, "status");
        if (!Arrays.asList("pending", "resolved").contains(status)) throw new HttpError(400, "Status must be pending or resolved");
        Map<String, Object> row = null;
        for (Map<String, Object> t : db.all("tickets")) if (text(t, "ticketID").equalsIgnoreCase(id)) { row = t; break; }
        if (row == null) throw new HttpError(404, "Ticket not found");
        row.put("status", status); db.save("tickets", row, "ticketID");
        return message("Support ticket state updated: " + status);
    }

    private Object createSchedule(Map<String, Object> in) {
        String staff = text(in, "staffID"), time = text(in, "shiftTime"), type = text(in, "shiftType"), date = text(in, "date");
        if (blank(staff) || blank(time) || blank(type) || blank(date)) throw new HttpError(400, "All schedule details are required");
        Map<String, Object> sm = db.find("staff", "staffID", staff);
        if (sm == null) throw new HttpError(400, "Contract staff member not found");
        for (Map<String, Object> s : db.all("schedules"))
            if (Objects.equals(s.get("staffID"), staff) && Objects.equals(s.get("date"), date))
                throw new HttpError(400, text(sm, "staffName") + " is already scheduled for a shift on " + date + "!");
        for (Map<String, Object> l : db.all("leaves")) {
            if (!Objects.equals(l.get("staffID"), staff) || !"approved".equals(l.get("leaveStatus"))) continue;
            String ls = first(text(l, "leaveStart"), text(l, "leaveDate")), le = first(text(l, "leaveEnd"), text(l, "leaveDate"));
            if (!blank(ls) && !blank(le) && ls.compareTo(date) <= 0 && date.compareTo(le) <= 0)
                throw new HttpError(400, "Cannot assign a shift to " + text(sm, "staffName") + " on " + date
                        + ". They have an approved " + l.get("leaveType") + " from " + ls + " to " + le + " (Leave ID: " + l.get("leaveID") + ").");
        }
        String start = text(in, "startShift"), end = text(in, "endShift");
        String[] halves = time.split(" - ", -1);
        if (blank(start)) start = halves.length > 1 ? halves[0] : "08:00";
        if (blank(end)) end = halves.length > 1 ? halves[1] : "16:00";
        String hours = "08:00";
        try { int mins = minutes(end) - minutes(start); if (mins < 0) mins += 1440; hours = String.format("%02d:%02d", mins / 60, mins % 60); } catch (Exception ignored) {}
        Map<String, Object> s = JsonStore.map("scheduleID", next("SCH", db.all("schedules")),
                "shiftTime", time, "shiftType", type, "staffID", staff, "staffName", sm.get("staffName"),
                "date", date, "startShift", start, "endShift", end, "totalHours", hours);
        db.add("schedules", s, "scheduleID");
        return created(JsonStore.map("message", "Shift schedule created successfully", "schedule", s));
    }

    private Object updateSchedule(String id, Map<String, Object> in) {
        Map<String, Object> s = db.find("schedules", "scheduleID", id);
        if (s == null) throw new HttpError(404, "Schedule not found");
        for (String key : Arrays.asList("shiftType", "shiftTime", "startShift", "endShift", "totalHours", "date"))
            if (in.containsKey(key)) s.put(key, in.get(key));
        db.save("schedules", s, "scheduleID");
        return ok(JsonStore.map("message", "Schedule shift updated successfully", "schedule", s));
    }

    private Object staffJoined() {
        Map<String, Map<String, Object>> logins = index(db.all("logins"), "userID");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> staff : db.all("staff")) {
            Map<String, Object> copy = copy(staff), l = logins.get(text(staff, "userID"));
            copy.put("userName", l == null ? "N/A" : l.get("userName"));
            copy.put("password", l == null ? "***" : l.get("userPassword")); result.add(copy);
        }
        return result;
    }

    private Object createStaff(Map<String, Object> in) {
        String name = text(in, "staffName"), position = text(in, "staffPosition"), username = text(in, "userName"), password = text(in, "password");
        if (blank(name) || blank(position) || blank(username) || blank(password)) throw new HttpError(400, "All staff details are required");
        List<Map<String, Object>> logins = db.all("logins"), staff = db.all("staff");
        for (Map<String, Object> l : logins) if (eqIgnoreCase(l.get("userName"), username)) throw new HttpError(400, "This login username is already in use");
        Map<String, Object> l = JsonStore.map("userID", next("U", logins), "userName", username, "userPassword", password, "userRole", "staff");
        Map<String, Object> s = JsonStore.map("staffID", next("S", staff), "staffName", name, "staffPosition", position, "userID", l.get("userID"));
        db.add("logins", l, "userID"); db.add("staff", s, "staffID");
        return created(JsonStore.map("message", "New contract staff member enrolled successfully!", "staff", s));
    }

    private Object deleteStaff(String id) {
        Map<String, Object> s = db.find("staff", "staffID", id);
        if (s == null) throw new HttpError(404, "Staff member not found");
        db.delete("logins", text(s, "userID")); db.delete("staff", id);
        return message("Contract staff enrollment revoked");
    }

    private Object updateStaff(String id, Map<String, Object> in) {
        String name = text(in, "staffName"), position = text(in, "staffPosition");
        if (blank(name) || blank(position)) throw new HttpError(400, "Name and Position are required");
        Map<String, Object> s = db.find("staff", "staffID", id);
        if (s == null) throw new HttpError(404, "Staff member not found");
        s.put("staffName", name); s.put("staffPosition", position); db.save("staff", s, "staffID");
        return message("Staff credentials adjusted successfully");
    }

    private Object updateCustomer(String id, Map<String, Object> in) {
        String name = text(in, "custName"), phone = text(in, "custPhone"), email = text(in, "custEmail");
        if (blank(name) || blank(phone)) throw new HttpError(400, "Name and Phone are required");
        Map<String, Object> c = db.find("customers", "custID", id);
        if (c == null) throw new HttpError(404, "Customer not found");
        if (!blank(email) && !email.equalsIgnoreCase(text(c, "custEmail"))) {
            for (Map<String, Object> other : db.all("customers"))
                if (!Objects.equals(other.get("custID"), id) && eqIgnoreCase(other.get("custEmail"), email))
                    throw new HttpError(400, "Email is already registered by another user");
            c.put("custEmail", email);
            for (Map<String, Object> l : db.all("logins")) if (Objects.equals(l.get("userID"), c.get("userID"))) {
                l.put("userName", email); db.save("logins", l, "userID");
            }
        }
        c.put("custName", name); c.put("custPhone", phone); db.save("customers", c, "custID");
        return ok(JsonStore.map("message", "Profile updated successfully", "customer", c));
    }

    private Object customerInvoices(String cust) {
        Map<String, Map<String, Object>> bookings = index(db.all("bookings"), "bookID");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> inv : db.all("invoices")) {
            Map<String, Object> b = bookings.get(text(inv, "bookID"));
            if (b != null && Objects.equals(b.get("custID"), cust)) result.add(inv);
        }
        return ok(result);
    }

    private Object invoicePdf(HttpExchange x, String id) throws IOException {
        Map<String, Object> invoice = null;
        String requested = id.trim().toUpperCase(Locale.ROOT);
        for (Map<String, Object> i : db.all("invoices")) if (text(i, "invoiceID").trim().equalsIgnoreCase(requested)) { invoice = i; break; }
        if (invoice == null) {
            String normalized = requested.replace("INV-", "").replace("INV_", "").replace("INV", "");
            for (Map<String, Object> i : db.all("invoices"))
                if (text(i, "invoiceID").trim().toUpperCase(Locale.ROOT).replace("INV-", "").replace("INV_", "").replace("INV", "").equals(normalized)) { invoice = i; break; }
        }
        if (invoice == null && requested.startsWith("INV-")) {
            String book = requested.substring(4);
            for (Map<String, Object> i : db.all("invoices")) if (text(i, "bookID").equalsIgnoreCase(book)) { invoice = i; break; }
        }
        if (invoice == null && requested.startsWith("B"))
            for (Map<String, Object> i : db.all("invoices")) if (text(i, "bookID").equalsIgnoreCase(requested)) { invoice = i; break; }
        if (invoice == null) throw new HttpError(404, "Invoice not found");
        Map<String, Object> booking = db.find("bookings", "bookID", text(invoice, "bookID"));
        String item = booking == null ? null : text(booking, "itemName");
        String rate = booking == null ? null : "RM " + booking.get("rate");
        byte[] pdf = simplePdf(Arrays.asList("Invoice: " + id, "Booking ID: " + invoice.get("bookID"),
                item == null ? null : "Item: " + item, rate == null ? null : "Rate: " + rate));
        Headers h = x.getResponseHeaders(); h.set("Content-Type", "application/pdf");
        String filename = id.replaceAll("[^A-Za-z0-9._-]", "_");
        h.set("Content-Disposition", "attachment; filename=\"" + filename + ".pdf\"");
        x.sendResponseHeaders(200, pdf.length); x.getResponseBody().write(pdf); x.close(); return null;
    }

    private static byte[] simplePdf(List<String> lines) {
        StringBuilder text = new StringBuilder("BT\n/F1 12 Tf\n100 800 Td\n");
        boolean first = true;
        for (String line : lines) if (line != null) {
            if (!first) text.append("0 -20 Td\n"); first = false;
            text.append("(").append(line.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)"))
                    .append(") Tj\n");
        }
        text.append("ET");
        String stream = text.toString();
        String[] objs = {"<< /Type /Catalog /Pages 2 0 R >>", "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
                "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>",
                "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
                "<< /Length " + stream.getBytes(StandardCharsets.ISO_8859_1).length + " >>\nstream\n" + stream + "\nendstream"};
        StringBuilder out = new StringBuilder("%PDF-1.4\n");
        List<Integer> offsets = new ArrayList<>(); offsets.add(0);
        for (int i = 0; i < objs.length; i++) { offsets.add(out.toString().getBytes(StandardCharsets.ISO_8859_1).length); out.append(i + 1).append(" 0 obj\n").append(objs[i]).append("\nendobj\n"); }
        int xref = out.toString().getBytes(StandardCharsets.ISO_8859_1).length;
        out.append("xref\n0 ").append(objs.length + 1).append("\n0000000000 65535 f \n");
        for (int i = 1; i < offsets.size(); i++) out.append(String.format("%010d 00000 n \n", offsets.get(i)));
        out.append("trailer\n<< /Size ").append(objs.length + 1).append(" /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF");
        return out.toString().getBytes(StandardCharsets.ISO_8859_1);
    }

    private Object filterReverse(String collection, String key, String value) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : db.all(collection)) if (Objects.equals(row.get(key), value)) result.add(row);
        return ok(reversed(result));
    }

    private static boolean overlaps(String type, String a, String b, String c, String d) {
        return "room".equals(type) ? a.compareTo(d) < 0 && b.compareTo(c) > 0
                : a.compareTo(d) <= 0 && b.compareTo(c) >= 0;
    }
    private static String defaultEnd(String date, boolean room) {
        if (!room) return date;
        try { return LocalDate.parse(date).plusDays(1).toString(); } catch (Exception e) { return date; }
    }
    private static String addDays(String date, int days) {
        try { return LocalDate.parse(date).plusDays(days).toString(); } catch (Exception e) { return date; }
    }
    private static int minutes(String time) {
        String[] p = time.split(":"); return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }
    static String next(String prefix, List<Map<String, Object>> rows) {
        long highest = 0;
        for (Map<String, Object> row : rows) {
            for (Map.Entry<String, Object> entry : row.entrySet()) {
                if (!entry.getKey().toLowerCase(Locale.ROOT).endsWith("id")
                        || !(entry.getValue() instanceof String id)
                        || !id.startsWith(prefix)) continue;
                String suffix = id.substring(prefix.length());
                if (suffix.matches("\\d+")) highest = Math.max(highest, Long.parseLong(suffix));
            }
        }
        return prefix + String.format("%03d", highest + 1);
    }
    private static String text(Map<String, Object> map, String key) {
        Object value = map.get(key); return value == null ? null : String.valueOf(value);
    }
    private static String first(String a, String b) { return blank(a) ? b : a; }
    private static boolean blank(String s) { return s == null || s.isEmpty(); }
    private static boolean eqIgnoreCase(Object a, String b) { return a != null && b != null && String.valueOf(a).equalsIgnoreCase(b); }
    private static double number(Object n) { try { return Double.parseDouble(String.valueOf(n)); } catch (Exception e) { return Double.NaN; } }
    private static Map<String, Object> copy(Map<String, Object> value) { return new LinkedHashMap<>(value); }
    private static Map<String, Map<String, Object>> index(List<Map<String, Object>> rows, String key) {
        Map<String, Map<String, Object>> result = new HashMap<>();
        for (Map<String, Object> row : rows) result.put(text(row, key), row);
        return result;
    }
    private static List<Map<String, Object>> reversed(List<Map<String, Object>> source) {
        List<Map<String, Object>> result = new ArrayList<>(source); Collections.reverse(result); return result;
    }
    private static Object[] ok(Object value) { return new Object[]{200, value}; }
    private static Object[] created(Object value) { return new Object[]{201, value}; }
    private static Object[] created(Object value, String code) { return new Object[]{201, value}; }
    private static Object[] message(String message) { return ok(JsonStore.map("message", message)); }
    private static String queryValue(HttpExchange x, String key) { return query(x).get(key); }
    private static Map<String, String> query(HttpExchange x) {
        Map<String, String> result = new HashMap<>();
        String raw = x.getRequestURI().getRawQuery(); if (raw == null) return result;
        for (String item : raw.split("&")) {
            String[] p = item.split("=", 2);
            try { result.put(URLDecoder.decode(p[0], "UTF-8"), p.length > 1 ? URLDecoder.decode(p[1], "UTF-8") : ""); }
            catch (Exception ignored) {}
        }
        return result;
    }

    private static Object readBody(HttpExchange x) throws IOException {
        byte[] bytes = x.getRequestBody().readAllBytes();
        if (bytes.length == 0) return new LinkedHashMap<String, Object>();
        return JsonStore.JSON.readValue(bytes, Object.class);
    }
    @SuppressWarnings("unchecked") private static Map<String, Object> cast(Object object) { return (Map<String, Object>) object; }
    private static void sendJson(HttpExchange x, int status, Object value) throws IOException {
        byte[] bytes = JsonStore.JSON.writeValueAsBytes(value);
        x.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        x.sendResponseHeaders(status, bytes.length); x.getResponseBody().write(bytes); x.close();
    }
    private static void serveStatic(HttpExchange x, String path) throws IOException {
        if (!"GET".equalsIgnoreCase(x.getRequestMethod()) && !"HEAD".equalsIgnoreCase(x.getRequestMethod())) {
            sendJson(x, 405, JsonStore.map("error", "Method Not Allowed")); return;
        }
        String relative = path.equals("/") ? "index.html" : path.substring(1);
        Path root = Path.of("public");
        Path requested = root.resolve(relative).normalize();
        if (!requested.startsWith(root)) { sendJson(x, 404, JsonStore.map("error", "Not Found")); return; }
        String resource = requested.toString().replace('\\', '/');
        InputStream input = ApiHandler.class.getClassLoader().getResourceAsStream(resource);
        if (input == null && !relative.contains(".")) {
            resource = "public/index.html";
            input = ApiHandler.class.getClassLoader().getResourceAsStream(resource);
        }
        if (input == null) { sendJson(x, 404, JsonStore.map("error", "Not Found")); return; }
        byte[] bytes = input.readAllBytes(); input.close();
        String ext = resource.substring(resource.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        String type = switch (ext) {
            case "html" -> "text/html";
            case "js" -> "application/javascript";
            case "css" -> "text/css";
            case "svg" -> "image/svg+xml";
            case "png" -> "image/png";
            case "jpg", "jpeg" -> "image/jpeg";
            default -> "application/octet-stream";
        };
        x.getResponseHeaders().set("Content-Type", type + (type.startsWith("text/") ? "; charset=utf-8" : ""));
        x.sendResponseHeaders(200, "HEAD".equalsIgnoreCase(x.getRequestMethod()) ? -1 : bytes.length);
        if (!"HEAD".equalsIgnoreCase(x.getRequestMethod())) x.getResponseBody().write(bytes);
        x.close();
    }
    private static final class HttpError extends RuntimeException {
        final int status; HttpError(int status, String message) { super(message); this.status = status; }
    }
}
