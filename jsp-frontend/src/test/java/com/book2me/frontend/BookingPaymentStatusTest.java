package com.book2me.frontend;

import com.book2me.da.customer.CustomerBookingsDA;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingPaymentStatusTest {
    private final LocalDate today = LocalDate.of(2026, 12, 30);

    @Test void showsLatestPaymentDecision() {
        var booking = Map.<String, Object>of("bookStatus", "pending_payment", "bookDate", "2027-01-02");
        assertEquals("payment_pending", CustomerBookingsDA.displayStatus(booking, List.of("rejected", "pending"), today));
        assertEquals("payment_rejected", CustomerBookingsDA.displayStatus(booking, List.of("pending", "rejected"), today));
        var verified = Map.<String, Object>of("bookStatus", "verified", "bookDate", "2027-01-02");
        assertEquals("payment_verified", CustomerBookingsDA.displayStatus(verified, List.of("rejected", "verified"), today));
        assertEquals("payment_rejected", CustomerBookingsDA.displayStatus(verified, List.of("rejected"), today));
    }

    @Test void rejectionTakesPrecedenceOverTimeout() {
        var booking = Map.<String, Object>of("bookStatus", "cancelled", "cancellationReason", "timeout");
        assertEquals("payment_rejected", CustomerBookingsDA.displayStatus(booking, List.of("rejected"), today));
        assertEquals("timed_out", CustomerBookingsDA.displayStatus(booking, List.of(), today));
    }
}
