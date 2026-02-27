package models;

public class DigitalProduct extends Product {

    private String downloadUrl;
    private double fileSizeMB;

    public DigitalProduct(int productId, String name, double price, int stockQuantity, Seller seller,
            String downloadUrl, double fileSizeMB) {
        super(productId, name, price, stockQuantity, seller);

        if (downloadUrl == null || downloadUrl.isBlank())
            throw new IllegalArgumentException("Download URL cannot be empty.");
        if (fileSizeMB <= 0)
            throw new IllegalArgumentException("File size must be greater than 0.");

        this.downloadUrl = downloadUrl.trim();
        this.fileSizeMB = fileSizeMB;
    }

    @Override
    public String getCategory() {
        return "Digital";
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public double getFileSizeMB() {
        return fileSizeMB;
    }

    public void setDownloadUrl(String downloadUrl) {
        if (downloadUrl == null || downloadUrl.isBlank())
            throw new IllegalArgumentException("Download URL cannot be empty.");
        this.downloadUrl = downloadUrl;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | %.1f MB | %s", fileSizeMB, downloadUrl);
    }
}
