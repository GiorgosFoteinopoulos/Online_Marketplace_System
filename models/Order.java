package models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import enums.OrderStatus;
import exceptions.OutOfStockException;
import exceptions.PaymentFailedException;
import interfaces.OrderObserver;
import interfaces.PaymentStrategy;
import interfaces.ShippingStrategy;

public class Order {

    private int orderId;
    private Buyer buyer;
    private List<OrderItem> items;
    private OrderStatus status;
    private PaymentStrategy paymentStrategy;
    private ShippingStrategy shippingStrategy;
    private List<OrderObserver> observers;
    private LocalDate createdDate;

    public Order(int orderId, Buyer buyer, List<OrderItem> items,
            PaymentStrategy paymentStrategy, ShippingStrategy shippingStrategy) {

        if (buyer == null)
            throw new IllegalArgumentException("Buyer cannot be null.");
        if (items == null || items.isEmpty())
            throw new IllegalArgumentException("Order must contain at least one item.");
        if (paymentStrategy == null)
            throw new IllegalArgumentException("Payment strategy cannot be null.");
        if (shippingStrategy == null)
            throw new IllegalArgumentException("Shipping strategy cannot be null.");

        this.orderId = orderId;
        this.buyer = buyer;
        this.items = new ArrayList<>(items); // Defensive copy
        this.paymentStrategy = paymentStrategy;
        this.shippingStrategy = shippingStrategy;
        this.status = OrderStatus.PENDING;
        this.observers = new ArrayList<>();
        this.createdDate = LocalDate.now();
    }

    public void addObserver(OrderObserver observer) {
        if (observer != null)
            observers.add(observer);
    }

    private void notifyPlaced() {
        for (OrderObserver o : observers)
            o.onOrderPlaced(this);
    }

    private void notifyShipped() {
        for (OrderObserver o : observers)
            o.onOrderShipped(this);
    }

    private void notifyCancelled() {
        for (OrderObserver o : observers)
            o.onOrderCancelled(this);
    }

    public boolean checkout() throws PaymentFailedException, OutOfStockException {
        if (status != OrderStatus.PENDING)
            throw new IllegalStateException("Only PENDING orders can be checked out.");

        double total = computeItemsTotal() + shippingStrategy.getCost(this);
        if (total <= 0)
            throw new PaymentFailedException(
                    String.format("Order total is invalid (€%.2f). Cannot process payment.", total));
        for (OrderItem item : items) {
            if (item.getProduct().getStockQuantity() < item.getQuantity())
                throw new OutOfStockException(
                        String.format("Insufficient stock for '%s'. Available: %d, Requested: %d",
                                item.getProduct().getName(),
                                item.getProduct().getStockQuantity(),
                                item.getQuantity()));
        }

        for (OrderItem item : items) {
            item.getProduct().reduceStock(item.getQuantity());
        }

        paymentStrategy.pay(total);

        status = OrderStatus.PAID;
        notifyPlaced();

        return true;
    }

    private double computeItemsTotal() {
        double total = 0;
        for (OrderItem item : items)
            total += item.getSubtotal();
        return total;
    }

    public void ship() {
        if (status != OrderStatus.PAID)
            throw new IllegalStateException("Only PAID orders can be shipped.");

        status = OrderStatus.SHIPPED;
        notifyShipped();
    }

    public void cancel() {
        if (status == OrderStatus.SHIPPED)
            throw new IllegalStateException("Cannot cancel an order that has already been shipped.");
        if (status == OrderStatus.CANCELLED)
            throw new IllegalStateException("Order is already cancelled.");

        if (status == OrderStatus.PAID) {
            for (OrderItem item : items) {
                item.getProduct().restockBy(item.getQuantity());
            }
        }

        status = OrderStatus.CANCELLED;
        notifyCancelled();
    }

    public double getTotal() {
        double itemsTotal = 0;
        for (OrderItem item : items)
            itemsTotal += item.getSubtotal();
        return itemsTotal + shippingStrategy.getCost(this);
    }

    public int getOrderId() {
        return orderId;
    }

    public Buyer getBuyer() {
        return buyer;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public PaymentStrategy getPaymentStrategy() {
        return paymentStrategy;
    }

    public ShippingStrategy getShippingStrategy() {
        return shippingStrategy;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Order #%d | %s | Buyer: %s | Date: %s%n",
                orderId, status, buyer.getUsername(), createdDate));
        for (OrderItem item : items)
            sb.append("    ").append(item).append("\n");
        sb.append(String.format("  Shipping : %s%n",
                shippingStrategy.getClass().getSimpleName()));
        sb.append(String.format("  Payment  : %s%n",
                paymentStrategy.getMethodName()));
        sb.append(String.format("  Total    : €%.2f", getTotal()));
        return sb.toString();
    }
}
