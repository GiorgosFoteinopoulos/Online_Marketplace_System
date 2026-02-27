package models;

import interfaces.ShippingStrategy;

public class StandardShipping implements ShippingStrategy {

    private double costPerKg;

    public StandardShipping(double costPerKg) {
        if (costPerKg < 0)
            throw new IllegalArgumentException("Cost per kg cannot be negative.");
        this.costPerKg = costPerKg;
    }

    public double getCost(Order order) {
        double totalWeight = 0;
        for (OrderItem item : order.getItems()) {
            if (item.getProduct() instanceof PhysicalProduct) {
                PhysicalProduct p = (PhysicalProduct) item.getProduct();
                totalWeight += p.getWeightKg() * item.getQuantity();
            }
        }
        return totalWeight * costPerKg;
    }

    @Override
    public String ship(Order order) {
        double cost = getCost(order);
        if (cost == 0) {
            return String.format(" Order #%d dispatched digitally — no physical shipping required.",
                    order.getOrderId());
        }
        return String.format(" Order #%d dispatched via Standard Shipping. " +
                "Estimated delivery: 3–5 business days. Cost: €%.2f",
                order.getOrderId(), cost);
    }

    public double getCostPerKg() {
        return costPerKg;
    }
}
