package models;

public class OrderItem {
    private Product product;
    private int quantity;
    private double priceAtPurchase;

    public OrderItem(Product product, int quantity) {
        if (product == null)
            throw new IllegalArgumentException("Product cannot be null.");
        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be at least 1.");

        this.product = product;
        this.quantity = quantity;
        this.priceAtPurchase = product.getPrice();
    }

    public double getSubtotal() {
        return priceAtPurchase * quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPriceAtPurchase() {
        return priceAtPurchase;
    }

    @Override
    public String toString() {
        return String.format("%-25s x%d @ €%.2f = €%.2f",
                product.getName(), quantity, priceAtPurchase, getSubtotal());
    }
}
