package enums;

public enum OrderStatus {
    PENDING("Pending - awaiting payment"),
    PAID("Paid - awaiting shipment"),
    SHIPPED("Shipped - on the way"),
    CANCELLED("Cancelled");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }
}
