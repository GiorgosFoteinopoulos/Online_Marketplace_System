package models;

import interfaces.ShippingStrategy;

public class ExpressShipping implements ShippingStrategy {

    private double flatFee;

    public ExpressShipping(double flatFee) {
        if (flatFee < 0)
            throw new IllegalArgumentException("Flat fee cannot be negative");
        this.flatFee = flatFee;
    }

    public double getCost(Order order) {
        for (OrderItem item : order.getItems()) {
            if (item.getProduct() instanceof PhysicalProduct) {
                return flatFee;
            }
        }
        return 0.0;
    }

    @Override
    public String ship(Order order) {
        double cost = getCost(order);
        if (cost == 0) {
            return String.format(" Order #%d dispatched digitally — express delivery not applicable.",
                    order.getOrderId());
        }
        return String.format(" Order #%d dispatched via Express Shipping. " +
                "Estimated delivery: next business day. Cost: €%.2f",
                order.getOrderId(), flatFee);
    }

    public double getFlatFee() {
        return flatFee;
    }
}
