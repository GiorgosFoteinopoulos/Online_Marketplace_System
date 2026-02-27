package models;

import java.util.ArrayList;
import java.util.List;

import exceptions.EmptyCartException;
import exceptions.InvalidLoginException;
import exceptions.OrderNotFoundException;
import exceptions.OutOfStockException;
import exceptions.PaymentFailedException;
import interfaces.PaymentStrategy;
import interfaces.ShippingStrategy;

public class Marketplace {
    private List<User> users;
    private List<Order> allOrders;
    private Adminlogger logger;
    private int nextUserId;
    private int nextOrderId;
    private int nextProductId;

    public Marketplace() {
        users = new ArrayList<>();
        allOrders = new ArrayList<>();
        logger = new Adminlogger();
        nextUserId = 1;
        nextOrderId = 1;
        nextProductId = 1;
        loadSampleData();
    }

    private void loadSampleData() {

        Seller techShop = registerSeller("techshop", "pass123", "TechShop Greece");
        Seller bookStore = registerSeller("bookstore", "pass456", "Athens Books");

        Buyer agnes = registerBuyer("agnes", "pass789", "agnes thompson");
        Buyer tom = registerBuyer("tom", "passabc", "tom brady");

        Admin admin = new Admin(nextUserId++, "admin", "admin123", allOrders, users, logger);
        users.add(admin);

        PhysicalProduct laptop = new PhysicalProduct(
                nextProductId++, "Laptop Pro 15\"", 1200.00, 10,
                techShop, 2.1, "38x26x2 cm");

        PhysicalProduct headphones = new PhysicalProduct(
                nextProductId++, "Noise-Cancel Headphones", 199.99, 25,
                techShop, 0.3, "20x18x8 cm");

        DigitalProduct javaBook = new DigitalProduct(
                nextProductId++, "Java OOP Masterclass", 49.99, 999,
                bookStore, "https://downloads.athensbooks.gr/java-oop", 45.5);

        DigitalProduct pythonCourse = new DigitalProduct(
                nextProductId++, "Python for Beginners", 29.99, 999,
                bookStore, "https://downloads.athensbooks.gr/python-intro", 120.0);

        PhysicalProduct keyboard = new PhysicalProduct(
                nextProductId++, "Mechanical Keyboard", 89.99, 15,
                techShop, 0.9, "44x14x4 cm");

        techShop.listProduct(laptop);
        techShop.listProduct(headphones);
        techShop.listProduct(keyboard);
        bookStore.listProduct(javaBook);
        bookStore.listProduct(pythonCourse);

    }

    public User login(String username, String password) throws InvalidLoginException {
        for (User u : users) {
            if (u.login(username, password))
                return u;
        }
        throw new InvalidLoginException("Invalid username or password.");
    }

    public Buyer registerBuyer(String username, String password, String fullname) {
        Buyer buyer = new Buyer(nextUserId++, username, password, fullname);
        users.add(buyer);
        return buyer;
    }

    public Seller registerSeller(String username, String password, String shopName) {
        Seller seller = new Seller(nextUserId++, username, password, shopName);
        users.add(seller);
        return seller;
    }

    public List<Product> searchProducts(String keyword, String category, double maxPrice) {
        List<Product> results = new ArrayList<>();

        for (User u : users) {
            if (u instanceof Seller) {
                Seller seller = (Seller) u;
                List<Product> matches = seller.getCatalogue().filter(p -> {
                    boolean matchesKeyword = keyword == null || keyword.isBlank()
                            || p.getName().toLowerCase().contains(keyword.toLowerCase());
                    boolean matchesCategory = category == null || category.isBlank()
                            || p.getCategory().equalsIgnoreCase(category);
                    boolean matchesPrice = maxPrice <= 0 || p.getPrice() <= maxPrice;
                    return matchesKeyword && matchesCategory && matchesPrice && p.isAvailable();
                });
                results.addAll(matches);
            }
        }
        return results;
    }

    public Order placeOrder(Buyer buyer, PaymentStrategy paymentStrategy, ShippingStrategy shippingStrategy)
            throws EmptyCartException, PaymentFailedException, OutOfStockException {
        Order order = new Order(nextOrderId++, buyer, buyer.getCart(), paymentStrategy, shippingStrategy);
        order.addObserver(new EmailNotification(buyer.getUsername() + "@marketplace.gr"));
        order.addObserver(logger);

        order.checkout();

        allOrders.add(order);
        buyer.addOrder(order);
        buyer.clearCart();

        return order;
    }

    public Order findOrderById(int orderId) throws OrderNotFoundException {
        for (Order o : allOrders) {
            if (o.getOrderId() == orderId)
                return o;
        }
        throw new OrderNotFoundException("Order #" + orderId + " not found.");
    }

    public List<User> getUsers() {
        return users;
    }

    public List<Order> getAllOrders() {
        return allOrders;
    }

    public Adminlogger getLogger() {
        return logger;
    }

    public int getNextProductId() {
        return nextProductId++;
    }
}
