package models;

import java.util.List;

import enums.OrderStatus;

public class Seller extends User {

    private String shopName;
    private Catalogue<Product> catalogue;

    public Seller(int userId, String username, String password, String shopName) {
        super(userId, username, password);

        if (shopName == null || shopName.isBlank())
            throw new IllegalArgumentException("Shop name cannot be empty.");

        this.shopName = shopName.trim();
        this.catalogue = new Catalogue<>();
    }

    public void listProduct(Product product) {
        if (product == null)
            throw new IllegalArgumentException("Product cannot be null.");
        catalogue.add(product);
    }

    public boolean removeProduct(int productId) {
        return catalogue.remove(productId);
    }

    public double getRevenue(List<Order> allOrders) {
        double revenue = 0;
        for (Order order : allOrders) {
            if (order.getStatus() == OrderStatus.SHIPPED ||
                    order.getStatus() == OrderStatus.PAID) {
                for (OrderItem item : order.getItems()) {
                    if (item.getProduct().getSeller().equals(this)) {
                        revenue += item.getSubtotal();
                    }
                }
            }
        }
        return revenue;
    }

    @Override
    public String getRole() {
        return "Seller";
    }

    public String getShopName() {
        return shopName;
    }

    public Catalogue<Product> getCatalogue() {
        return catalogue;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Shop: %s | Products: %d",
                shopName, catalogue.size());
    }
}
