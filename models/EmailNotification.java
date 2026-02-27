package models;

import interfaces.OrderObserver;

public class EmailNotification implements OrderObserver {

    private String emailAddress;

    public EmailNotification(String emailAddress) {
        if (emailAddress == null || !emailAddress.contains("@"))
            throw new IllegalArgumentException("Invalid email address.");
        this.emailAddress = emailAddress;
    }

    @Override
    public void onOrderPlaced(Order order) {
        System.out.printf("   EMAIL → %s | Order #%d confirmed. Total: €%.2f | Payment: %s%n",
                emailAddress,
                order.getOrderId(),
                order.getTotal(),
                order.getPaymentStrategy().getMethodName());
    }

    @Override
    public void onOrderShipped(Order order) {
        System.out.printf("   EMAIL → %s | Order #%d has been shipped! %s%n",
                emailAddress,
                order.getOrderId(),
                order.getShippingStrategy().ship(order));
    }

    @Override
    public void onOrderCancelled(Order order) {
        System.out.printf("   EMAIL → %s | Order #%d has been cancelled.%n",
                emailAddress,
                order.getOrderId());
    }

    public String getEmailAddress() {
        return emailAddress;
    }
}
