package com.book2me.da.customer;

import com.book2me.JsonStore;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class CustomerPaymentsDA {
    private final JsonStore store;

    public CustomerPaymentsDA(JsonStore store) {
        this.store = store;
    }

    public List<Map<String, Object>> findForCustomer(String customerId) {
        Map<String, Map<String, Object>> bookings = index(store.all("bookings"), "bookID");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> payment : store.all("payments")) {
            Map<String, Object> booking = bookings.get(text(payment, "bookID"));
            if (booking == null || !Objects.equals(booking.get("custID"), customerId)) continue;
            Map<String, Object> row = new LinkedHashMap<>(payment);
            row.put("bookType", booking.get("bookType"));
            row.put("itemName", booking.get("itemName"));
            row.put("rate", booking.get("rate"));
            row.put("bookDate", booking.get("bookDate"));
            result.add(row);
        }
        Collections.reverse(result);
        return result;
    }

    public List<Map<String, Object>> invoicesForCustomer(String customerId) {
        Map<String, Map<String, Object>> bookings = index(store.all("bookings"), "bookID");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> invoice : store.all("invoices")) {
            Map<String, Object> booking = bookings.get(text(invoice, "bookID"));
            if (booking != null && Objects.equals(booking.get("custID"), customerId)) result.add(invoice);
        }
        return result;
    }

    public PaymentCreation create(String bookingId, String method) {
        Map<String, Object> booking = store.find("bookings", "bookID", bookingId);
        if (booking == null) return new PaymentCreation(PaymentCreation.Status.BOOKING_NOT_FOUND, null);
        if (!"pending_payment".equals(booking.get("bookStatus"))) {
            return new PaymentCreation(PaymentCreation.Status.NOT_AWAITING_PAYMENT, null);
        }

        List<Map<String, Object>> payments = store.all("payments");
        for (Map<String, Object> payment : payments) {
            if (Objects.equals(payment.get("bookID"), bookingId)
                    && !"rejected".equals(payment.get("paymentStatus"))) {
                return new PaymentCreation(PaymentCreation.Status.ALREADY_IN_PROGRESS, null);
            }
        }

        booking.put("bookStatus", "verified");
        store.save("bookings", booking, "bookID");
        Map<String, Object> payment = JsonStore.map(
                "paymentID", JsonStore.nextId("P", payments),
                "bookID", bookingId,
                "paymentDate", LocalDate.now().toString(),
                "paymentStatus", "verified",
                "paymentMethod", method);
        store.add("payments", payment, "paymentID");

        List<Map<String, Object>> invoices = store.all("invoices");
        boolean invoiceExists = false;
        for (Map<String, Object> invoice : invoices) {
            if (Objects.equals(invoice.get("bookID"), bookingId)) invoiceExists = true;
        }
        if (!invoiceExists) {
            String invoiceId = JsonStore.nextId("INV", invoices);
            store.add("invoices", JsonStore.map(
                    "invoiveID", invoiceId,
                    "invoiceID", invoiceId,
                    "invoiceDate", LocalDate.now().toString(),
                    "description", "Invoice for Booking " + bookingId + " (" + method + ")",
                    "paymentMethod", method,
                    "bookID", bookingId), "invoiceID");
        }
        return new PaymentCreation(PaymentCreation.Status.CREATED, payment);
    }

    private static Map<String, Map<String, Object>> index(List<Map<String, Object>> rows, String key) {
        Map<String, Map<String, Object>> result = new HashMap<>();
        for (Map<String, Object> row : rows) result.put(text(row, key), row);
        return result;
    }

    private static String text(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value == null ? null : String.valueOf(value);
    }

    public static final class PaymentCreation {
        public enum Status {
            CREATED,
            BOOKING_NOT_FOUND,
            NOT_AWAITING_PAYMENT,
            ALREADY_IN_PROGRESS
        }

        private final Status status;
        private final Map<String, Object> payment;

        private PaymentCreation(Status status, Map<String, Object> payment) {
            this.status = status;
            this.payment = payment;
        }

        public Status status() {
            return status;
        }

        public Map<String, Object> payment() {
            return payment;
        }
    }
}
