package models;

import exceptions.OutOfStockException;

public abstract class Product {
    private int productId;
    private String name;
    private double price;
    private int stockQuantity;
    private Seller seller;

    public Product(int productId, String name, double price, int stockQuantity, Seller seller) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Product name cannot be empty.");
        if (price <= 0)
            throw new IllegalArgumentException("Price must be greater than 0.");
        if (stockQuantity < 0)
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        if (seller == null)
            throw new IllegalArgumentException("Seller cannot be null.");

        this.productId = productId;
        this.name = name.trim();
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.seller = seller;
    }

    public void reduceStock(int qty) throws OutOfStockException {
        if (qty <= 0)
            throw new IllegalArgumentException("Quantity to reduce must be positive.");
        if (qty > stockQuantity)
            throw new OutOfStockException(String.format("Insufficient stock for \"%s\". Available: %d, Requested: %d",
                    name, stockQuantity, qty));
        stockQuantity -= qty;
    }

    public boolean isAvailable() {
        return stockQuantity > 0;
    }

    public abstract String getCategory();

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public Seller getSeller() {
        return seller;
    }

    public void setPrice(double price) {
        if (price <= 0)
            throw new IllegalArgumentException("Price must be greater than 0.");
        this.price = price;
    }

    public void restockBy(int qty) {
        if (qty <= 0)
            throw new IllegalArgumentException("Restock quantity must be positive.");
        this.stockQuantity += qty;
    }

    @Override
    public String toString() {
        return String.format("#%d [%-12s] %-25s | €%.2f | Stock: %d | Seller: %s",
                productId, getCategory(), name, price, stockQuantity,
                seller.getUsername());
    }

}
