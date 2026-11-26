package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Satu pesanan pelanggan beserta kursi yang dipesan.
 */
public class Booking {
    private final int id;
    private final String code;
    private final int scheduleId;
    private final Customer customer;
    private final List<Integer> seats;
    private final double total;
    private final LocalDateTime date;

    public Booking(int id, String code, int scheduleId, Customer customer, List<Integer> seats, double total, LocalDateTime date) {
        this.id = id;
        this.code = code;
        this.scheduleId = scheduleId;
        this.customer = customer;
        this.seats = Collections.unmodifiableList(new ArrayList<>(seats));
        this.total = total;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<Integer> getSeats() {
        return seats;
    }

    public double getTotal() {
        return total;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
