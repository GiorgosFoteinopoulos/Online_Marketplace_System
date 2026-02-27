package models;

import java.util.ArrayList;
import java.util.List;

import exceptions.OutOfStockException;

public class Buyer extends User {

    private String fullName;
    private List<OrderItem> cart;
    private List<Order> orders;

    public Buyer(int userId, String username, String password, String fullName) {
        super(userId, username, password);

        if (fullName == null || fullName.isBlank())
            throw new IllegalArgumentException("Full name cannot be empty.");

        this.fullName = fullName.trim();
        this.cart = new ArrayList<>();
        this.orders = new ArrayList<>();

    }

    public void addToCart(Product product, int quantity) throws OutOfStockException {

        if (product == null)
            throw new IllegalArgumentException("Product cannot be null.");
        if (!product.isAvailable())
            throw new OutOfStockException("\"" + product.getName() + "\" is out of stock.");
        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be at least 1.");

        for (OrderItem item : cart) {
            if (item.getProduct().getProductId() == product.getProductId()) {
                cart.remove(item);
                cart.add(new OrderItem(product, item.getQuantity() + quantity));
                return;
            }
        }

        cart.add(new OrderItem(product, quantity));
        System.out.printf("  ✓ Added \"%s\" x%d to cart.%n", product.getName(), quantity);
    }

    public void clearCart() {
        cart.clear();
    }

    public double getCartTotal() {
        double total = 0;
        for (OrderItem item : cart)
            total += item.getSubtotal();
        return total;
    }

    public void addOrder(Order order) {
        orders.add(order);
    }

    @Override
    public String getRole() {
        return "Buyer";
    }

    public String getFullName() {
        return fullName;
    }

    public List<OrderItem> getCart() {
        return cart;
    }

    public List<Order> getOrders() {
        return orders;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Name: %s | Orders: %d | Cart Items: %d",
                fullName, orders.size(), cart.size());
    }
}
