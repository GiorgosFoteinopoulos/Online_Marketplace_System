package models;

public class PhysicalProduct extends Product {

    private double weightKg;
    private String dimensions;

    public PhysicalProduct(int productId, String name, double price, int stockQuantity, Seller seller, double weightKg,
            String dimensions) {
        super(productId, name, price, stockQuantity, seller);

        if (weightKg <= 0)
            throw new IllegalArgumentException("Weight must be greater than 0.");
        if (dimensions == null || dimensions.isBlank())
            throw new IllegalArgumentException("Dimensions cannot be empty.");

        this.weightKg = weightKg;
        this.dimensions = dimensions;
    }

    @Override
    public String getCategory() {
        return "Physical";
    }

    public double getWeightKg() {
        return weightKg;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setWeightKg(double weightKg) {
        if (weightKg <= 0)
            throw new IllegalArgumentException("Weight must be greater than 0.");
        this.weightKg = weightKg;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | %.2f kg | %s", weightKg, dimensions);
    }
}
