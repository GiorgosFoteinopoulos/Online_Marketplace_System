package models;

import java.util.List;
import java.util.Scanner;

import exceptions.EmptyCartException;
import exceptions.InvalidLoginException;
import exceptions.OrderNotFoundException;
import exceptions.OutOfStockException;
import exceptions.PaymentFailedException;
import interfaces.PaymentStrategy;
import interfaces.ShippingStrategy;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Marketplace marketplace = new Marketplace();

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║      Welcome to the Marketplace      ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;

        while (running) {
            User user = promptLogin();
            if (user == null) {
                running = false;
            } else if (user instanceof Buyer) {
                showBuyerMenu((Buyer) user);
            } else if (user instanceof Seller) {
                showSellerMenu((Seller) user);
            } else if (user instanceof Admin) {
                showAdminMenu((Admin) user);
            }
        }

        System.out.println("\nThank you for visiting the Marketplace. Goodbye!");
        scanner.close();
    }

    private static User promptLogin() {
        System.out.println("\n---------------------------------------------------");
        System.out.println(" 1. Login");
        System.out.println(" 0. Exit");
        System.out.print(" Choice: ");
        if (scanner.nextLine().trim().equals("0"))
            return null;

        System.out.print(" Username: ");
        String username = scanner.nextLine().trim();
        System.out.print(" Password: ");
        String password = scanner.nextLine().trim();

        try {
            User user = marketplace.login(username, password);
            System.out.println(" Welcome, " + user.getUsername() + "! (" + user.getRole() + ")");
            return user;
        } catch (InvalidLoginException e) {
            System.out.println(" x " + e.getMessage());
            return promptLogin();
        }
    }

    private static void showBuyerMenu(Buyer buyer) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n============ BUYER MENU =================");
            System.out.println(" 1. Browse / search products");
            System.out.println(" 2. Add product to cart");
            System.out.println(" 3. View cart");
            System.out.println(" 4. Place order");
            System.out.println(" 5. View my orders");
            System.out.println(" 6. Cancel an order");
            System.out.println(" 0. Logout");
            System.out.println(" Choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    searchProducts();
                    break;
                case "2":
                    addToCart(buyer);
                    break;
                case "3":
                    viewCart(buyer);
                    break;
                case "4":
                    placeOrder(buyer);
                    break;
                case "5":
                    viewOrders(buyer);
                    break;
                case "6":
                    cancelOrder(buyer);
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println(" Invalid option. ");
            }
        }
    }

    private static void showSellerMenu(Seller seller) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n========== SELLER MENU =============");
            System.out.println(" 1. View my catalogue");
            System.out.println(" 2. List a new physical product");
            System.out.println(" 3. List a new digital product");
            System.out.println(" 4. Remove a product");
            System.out.println(" 0. Logout");
            System.out.print(" Choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    viewCatalogue(seller);
                    break;
                case "2":
                    listPhysicalProduct(seller);
                    break;
                case "3":
                    listDigitalProduct(seller);
                    break;
                case "4":
                    removeProduct(seller);
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println(" Invalid option.");
            }
        }
    }

    private static void showAdminMenu(Admin admin) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n======== ADMIN MENU ===============");
            System.out.println("1. View all orders");
            System.out.println(" 2. Ship an order");
            System.out.println(" 3. Generate marketplace report");
            System.out.println(" 4. View audit log");
            System.out.println(" 0. Logout");
            System.out.print(" Choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    viewAllOrders();
                    break;
                case "2":
                    shipOrder();
                    break;
                case "3":
                    System.out.println(admin.generateReport());
                    break;
                case "4":
                    admin.getLogger().printAllLogs();
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println(" Invalid option.");
            }
        }
    }

    private static void searchProducts() {
        System.out.print(" Keyword (blank = all)               :  ");
        String keyword = scanner.nextLine().trim();
        System.out.print(" Category (Physical/Digital/blank): ");
        String category = scanner.nextLine().trim();
        System.out.print(" Max price - 0 for no limit        : ");
        double maxPrice = 0;
        try {
            maxPrice = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            maxPrice = 0;
        }

        List<Product> results = marketplace.searchProducts(keyword, category, maxPrice);
        System.out.println("\n -- Search Results -------------------------");
        if (results.isEmpty())
            System.out.println("  No products found.");
        else
            for (Product p : results)
                System.out.println("  . " + p);
    }

    private static void addToCart(Buyer buyer) {
        searchProducts();
        System.out.print("\n Product ID to add: ");
        try {
            int productId = Integer.parseInt(scanner.nextLine().trim());
            System.out.print(" Quantity                 :  ");
            int qty = Integer.parseInt(scanner.nextLine().trim());

            Product found = findProductById(productId);
            if (found == null) {
                System.out.println(" x Product not found.");
                return;
            }
            buyer.addToCart(found, qty);
        } catch (OutOfStockException e) {
            System.out.println(" x " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println(" x Invalid input.");
        }
    }

    private static void viewCart(Buyer buyer) {
        System.out.println("\n---- Your Cart ---------------------------");
        if (buyer.getCart().isEmpty()) {
            System.out.println("  Cart is empty.");
            return;
        }
        for (OrderItem item : buyer.getCart())
            System.out.println("  . " + item);
        System.out.printf("%n  Cart Total: Euros%.2f%n", buyer.getCartTotal());
    }

    private static void placeOrder(Buyer buyer) {
        viewCart(buyer);
        if (buyer.getCart().isEmpty())
            return;

        System.out.println("\n  Payment method:");
        System.out.println(" 1. Credit Card");
        System.out.println(" 2. PayPal");
        System.out.print(" Choice: ");
        PaymentStrategy payment = null;

        try {
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print(" Card Number (16 digits): ");
                    String card = scanner.nextLine().trim();
                    System.out.print(" CVV (3 digits)         : ");
                    String cvv = scanner.nextLine().trim();
                    payment = new CreditCardPayment(card, cvv);
                    break;
                case "2":
                    System.out.print(" PayPal email: ");
                    payment = new PayPalPayment(scanner.nextLine().trim());
                    break;
                default:
                    System.out.println(" Invalid choice.");
                    return;
            }
        } catch (IllegalArgumentException e) {
            System.out.println(" x " + e.getMessage());
            return;
        }

        System.out.println("\n Shipping method: ");
        System.out.println(" 1. Standard (Euros 2.50/kg)");
        System.out.println(" 2. Express (Euros 15.00 flat)");
        System.out.print(" Choice: ");
        ShippingStrategy shipping;
        switch (scanner.nextLine().trim()) {
            case "2":
                shipping = new ExpressShipping(15.00);
                break;
            default:
                shipping = new StandardShipping(2.50);
                break;
        }

        try {
            Order order = marketplace.placeOrder(buyer, payment, shipping);
            System.out.println("\n Order placed successfully!");
            System.out.println(" " + order);
        } catch (EmptyCartException | PaymentFailedException | OutOfStockException e) {
            System.out.println(" x " + e.getMessage());
        }
    }

    private static void viewOrders(Buyer buyer) {
        System.out.println("\n --- Your Orders ----------------------------");
        if (buyer.getOrders().isEmpty()) {
            System.out.println(" No orders yet.");
            return;
        }
        for (Order o : buyer.getOrders()) {
            System.out.println(" ----------------------------------------");
            System.out.println(" " + o);
        }
    }

    private static void cancelOrder(Buyer buyer) {
        viewOrders(buyer);
        System.out.println("\n Order ID to cancel: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Order order = marketplace.findOrderById(id);
            if (!order.getBuyer().equals(buyer)) {
                System.out.println(" x That order does not belong to you.");
                return;
            }
            order.cancel();
            System.out.println(" Order #" + id + " cancelled");
        } catch (OrderNotFoundException | IllegalStateException e) {
            System.out.println(" x " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println(" x Invalid input.");
        }
    }

    private static void viewCatalogue(Seller seller) {
        System.out.println("\n --- Your Catalogue ------------------------");
        if (seller.getCatalogue().isEmpty()) {
            System.out.println(" No products listed.");
            return;
        }
        System.out.print(seller.getCatalogue());
    }

    private static void listPhysicalProduct(Seller seller) {
        try {
            System.out.print("  Product name   : ");
            String name = scanner.nextLine().trim();
            System.out.print("  Price (€)      : ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("  Stock quantity : ");
            int stock = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("  Weight (kg)    : ");
            double weight = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("  Dimensions     : ");
            String dims = scanner.nextLine().trim();

            PhysicalProduct p = new PhysicalProduct(
                    marketplace.getNextProductId(), name, price, stock, seller, weight, dims);
            seller.listProduct(p);
            System.out.println("  ✓ Listed: " + p);
        } catch (IllegalArgumentException e) {
            System.out.println("  ✗ " + e.getMessage());
        }
    }

    private static void listDigitalProduct(Seller seller) {
        try {
            System.out.print(" Product name   :");
            String name = scanner.nextLine().trim();
            System.out.print(" Price (Euros)  :");
            double price = Double.parseDouble(scanner.nextLine().trim());
            System.out.print(" Stock quantity :");
            int stock = Integer.parseInt(scanner.nextLine().trim());
            System.out.print(" Download URL   :");
            String url = scanner.nextLine().trim();
            System.out.print(" File size (MB) :");
            double size = Double.parseDouble(scanner.nextLine().trim());

            DigitalProduct p = new DigitalProduct(marketplace.getNextProductId(), name, price, stock, seller, url,
                    size);
            seller.listProduct(p);
            System.out.println(" Listed: " + p);
        } catch (IllegalArgumentException e) {
            System.out.println(" x " + e.getMessage());
        }
    }

    private static void removeProduct(Seller seller) {
        viewCatalogue(seller);
        System.out.print("\n Product ID to remove: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            boolean removed = seller.removeProduct(id);
            System.out.println(removed ? " Product removed." : " x Product not found.");
        } catch (NumberFormatException e) {
            System.out.println(" x Invalid input.");
        }
    }

    private static void viewAllOrders() {
        List<Order> orders = marketplace.getAllOrders();
        System.out.println("\n --- All Orders ------------------");
        if (orders.isEmpty()) {
            System.out.println(" No orders yet. ");
            return;
        }
        for (Order o : orders) {
            System.out.println(" ------------------------------------");
            System.out.println("  . " + o);
        }
    }

    private static void shipOrder() {
        viewAllOrders();
        System.out.println("\n Order ID to ship: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Order order = marketplace.findOrderById(id);
            order.ship();
            System.out.println(" Order #" + id + " marked as shipped.");
        } catch (OrderNotFoundException | IllegalStateException e) {
            System.out.println(" x " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println(" x Invalid input");
        }
    }

    private static Product findProductById(int productId) {
        for (User u : marketplace.getUsers()) {
            if (u instanceof Seller) {
                try {
                    return ((Seller) u).getCatalogue().findById(productId);
                } catch (OrderNotFoundException ignored) {
                }
            }
        }
        return null;
    }
}
