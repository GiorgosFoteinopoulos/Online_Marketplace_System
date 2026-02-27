package models;

import java.util.List;

public class Admin extends User {

    private List<Order> allOrders;
    private List<User> allUsers;
    private Adminlogger logger;

    public Admin(int userId, String username, String password, List<Order> allOrders, List<User> allUsers,
            Adminlogger logger) {
        super(userId, username, password);

        if (allOrders == null || allUsers == null || logger == null)
            throw new IllegalArgumentException("Admin dependencies cannot be null.");

        this.allOrders = allOrders;
        this.allUsers = allUsers;
        this.logger = logger;

    }

    public String generateReport() {
        StringBuilder sb = new StringBuilder();

        sb.append("╔══════════════════════════════════════════╗\n");
        sb.append("║       MARKETPLACE ADMIN REPORT           ║\n");
        sb.append("╠══════════════════════════════════════════╣\n");

        int pending = 0, paid = 0, shipped = 0, cancelled = 0;
        for (Order o : allOrders) {
            switch (o.getStatus()) {
                case PENDING:
                    pending++;
                    break;
                case PAID:
                    paid++;
                    break;
                case SHIPPED:
                    shipped++;
                    break;
                case CANCELLED:
                    cancelled++;
                    break;
            }
        }

        sb.append(String.format("  Total Orders  : %d%n", allOrders.size()));
        sb.append(String.format("  Pending       : %d%n", pending));
        sb.append(String.format("  Paid          : %d%n", paid));
        sb.append(String.format("  Shipped       : %d%n", shipped));
        sb.append(String.format("  Cancelled     : %d%n", cancelled));
        sb.append("══════════════════════════════════════════\n");

        sb.append(" Revenue by Seller: \n");
        double platformTotal = 0;
        for (User u : allUsers) {
            if (u instanceof Seller) {
                Seller seller = (Seller) u;
                double revenue = seller.getRevenue(allOrders);
                platformTotal += revenue;
                sb.append(String.format("    %-20s (%-15s) → €%.2f%n",
                        seller.getShopName(), seller.getUsername(), revenue));
            }
        }
        sb.append("══════════════════════════════════════════\n");
        sb.append(String.format("  Platform Total Revenue : €%.2f%n", platformTotal));
        sb.append("╚══════════════════════════════════════════╝\n");

        return sb.toString();

    }

    @Override
    public String getRole() {
        return "Admin";
    }

    public Adminlogger getLogger() {
        return logger;
    }

    public List<Order> getAllOrders() {
        return allOrders;
    }

    public List<User> getAllUsers() {
        return allUsers;
    }
}
