package models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import interfaces.OrderObserver;

public class Adminlogger implements OrderObserver {

    private List<String> logs;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:MM:ss");

    public Adminlogger() {
        this.logs = new ArrayList<>();
    }

    @Override
    public void onOrderPlaced(Order order) {
        String entry = String.format("[%s] ORDER PLACED  — #%d | Buyer: %s | Total: €%.2f | Payment: %s",
                timestamp(),
                order.getOrderId(),
                order.getBuyer().getUsername(),
                order.getTotal(),
                order.getPaymentStrategy().getMethodName());
        logs.add(entry);
        System.out.println("   LOG: " + entry);
    }

    @Override
    public void onOrderShipped(Order order) {
        String entry = String.format("[%s] ORDER SHIPPED — #%d | Buyer: %s | Shipping: %s",
                timestamp(),
                order.getOrderId(),
                order.getBuyer().getUsername(),
                order.getShippingStrategy().getClass().getSimpleName());
        logs.add(entry);
        System.out.println("  LOG: " + entry);
    }

    @Override
    public void onOrderCancelled(Order order) {
        String entry = String.format("[%s] ORDER CANCELLED - #%d | Buyer: %s", timestamp(), order.getOrderId(),
                order.getBuyer().getUsername());
        logs.add(entry);
        System.out.println(" LOG: " + entry);
    }

    public List<String> getLogs() {
        return logs;
    }

    public void printAllLogs() {
        if (logs.isEmpty()) {
            System.out.println(" No events logged yet.");
            return;
        }
        for (String log : logs)
            System.out.println(" " + log);
    }

    private String timestamp() {
        LocalDateTime now = LocalDateTime.now();
        return String.format("%02d/%02d/%04d %02d:%02d:%02d",
                now.getDayOfMonth(),
                now.getMonthValue(),
                now.getYear(),
                now.getHour(),
                now.getMinute(),
                now.getSecond());
    }
}
