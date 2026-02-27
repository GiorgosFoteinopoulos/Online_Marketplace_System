# 🛒 Online Marketplace System

A Java console application simulating an online marketplace platform built for advanced OOP practice.
Sellers list physical and digital products, buyers browse and order them, and an admin oversees
the entire platform. The project introduces the **Strategy** and **Observer** design patterns,
**generics**, and a full order lifecycle with payment and shipping plug-ins.

---

## 📁 Project Structure

```
├── Main.java                        # Entry point — login loop and all menus
├── Marketplace.java                 # Central controller — manages all data
│
├── model/users
│   ├── User.java                    # Abstract base class for all users
│   ├── Buyer.java                   # Buyer role — cart, orders
│   ├── Seller.java                  # Seller role — catalogue, revenue
│   └── Admin.java                   # Admin role — reports, audit log
│
├── model/products
│   ├── Product.java                 # Abstract base class for all products
│   ├── PhysicalProduct.java         # Tangible product with weight/dimensions
│   └── DigitalProduct.java          # Downloadable product with URL/file size
│
├── model/
│   ├── Order.java                   # Order lifecycle — PENDING→PAID→SHIPPED
│   ├── OrderItem.java               # Single line item with price snapshot
│   └── Catalogue.java               # Generic catalogue: Catalogue<T extends Product>
│
├── enums/
│   └── OrderStatus.java             # PENDING, PAID, SHIPPED, CANCELLED
│
├── strategy/payment
│   ├── PaymentStrategy.java         # Interface — pay(), getMethodName()
│   ├── CreditCardPayment.java       # Validates 16-digit card + 3-digit CVV
│   └── PayPalPayment.java           # Validates email format
│
├── strategy/shipping
│   ├── ShippingStrategy.java        # Interface — ship(), getCost()
│   ├── StandardShipping.java        # Cost per kg — free for digital-only orders
│   └── ExpressShipping.java         # Flat fee — free for digital-only orders
│
├── observer/
│   ├── OrderObserver.java           # Interface — onOrderPlaced/Shipped/Cancelled
│   ├── EmailNotification.java       # Prints email-style confirmation to console
│   └── AdminLogger.java             # Timestamped audit log of all order events
│
└── exceptions/
    ├── OutOfStockException.java
    ├── PaymentFailedException.java
    ├── OrderNotFoundException.java
    ├── InvalidLoginException.java
    └── EmptyCartException.java
```

> **Note:** All files are in the default package (same folder). The structure above reflects logical grouping only.

---

## ▶️ How to Run

### Requirements
- Java 11 or higher (uses `LocalDate`, `LocalDateTime` from `java.time`)

### Compile
```bash
javac *.java
```

### Run
```bash
java Main
```

---

## 🔐 Sample Login Credentials

| Username    | Password   | Role   |
|-------------|------------|--------|
| `alice`     | `pass789`  | Buyer  |
| `bob`       | `passabc`  | Buyer  |
| `techshop`  | `pass123`  | Seller |
| `bookstore` | `pass456`  | Seller |
| `admin`     | `admin123` | Admin  |

---

## ✅ Features

### Buyer
- Browse all available products or search by keyword, category, and max price
- Add products to cart (stock availability checked immediately)
- View cart with running total
- Place order — choose payment method and shipping strategy
- View full order history
- Cancel a PENDING or PAID order (stock automatically restored)

### Seller
- View personal product catalogue
- List new physical products (name, price, stock, weight, dimensions)
- List new digital products (name, price, stock, download URL, file size)
- Remove a product from catalogue

### Admin
- View all orders across the system
- Ship a PAID order (triggers observer notifications)
- Generate full marketplace report (order breakdown, revenue per seller, platform total)
- View full timestamped audit log of all order events

---

## 🧱 OOP Concepts Demonstrated

| Concept | Where Applied |
|---|---|
| **Inheritance** | `Buyer`, `Seller`, `Admin` extend `User`; `PhysicalProduct`, `DigitalProduct` extend `Product` |
| **Abstract Classes** | `User`, `Product` |
| **Interfaces** | `PaymentStrategy`, `ShippingStrategy`, `OrderObserver` |
| **Polymorphism** | `pay()`, `getCost()`, `ship()`, `onOrderPlaced()` called without knowing the concrete type |
| **Encapsulation** | All fields `private`, accessed via getters/setters |
| **Generics** | `Catalogue<T extends Product>` — bounded type parameter |
| **Strategy Pattern** | Payment and shipping plugged into `Order` at runtime — swappable without changing `Order` |
| **Observer Pattern** | `Order` notifies `EmailNotification` and `AdminLogger` on every state change |
| **Enum** | `OrderStatus` — PENDING, PAID, SHIPPED, CANCELLED with descriptions |
| **Composition** | `Order` owns `List<OrderItem>` and `List<OrderObserver>`; `Buyer` owns cart and orders |
| **Collections** | `ArrayList` and `Predicate<T>` lambda filtering in `Catalogue` |
| **Exception Handling** | 5 custom exceptions covering stock, payment, login, cart, and lookup failures |
| **java.time API** | `LocalDate` on `Order`, `LocalDateTime` timestamps in `AdminLogger` |

---

## 🔄 Design Patterns

### Strategy Pattern
`Order` holds a `PaymentStrategy` and a `ShippingStrategy` — both set at construction time by the buyer's choices. The order never knows or cares whether it is paying by card or PayPal, or shipping via standard or express. Swapping the strategy changes the behaviour entirely without touching `Order`.

```
Order ──► PaymentStrategy  (CreditCardPayment | PayPalPayment)
Order ──► ShippingStrategy (StandardShipping  | ExpressShipping)
```

### Observer Pattern
`Order` maintains a list of `OrderObserver` instances. Whenever the order transitions state, it calls `notifyPlaced()`, `notifyShipped()`, or `notifyCancelled()` — which loops through all observers and fires the matching method. Adding a new notification channel (e.g. SMS) requires zero changes to `Order`.

```
Order ──► OrderObserver[]  (EmailNotification, AdminLogger)
```

---

## 💡 Catalogue Generic

`Catalogue<T extends Product>` is a reusable generic container. The bounded type parameter ensures only `Product` subclasses can be stored. Its `filter()` method accepts a `Predicate<T>` lambda for flexible, type-safe searching:

```java
catalogue.filter(p -> p.getPrice() < 50.0)
catalogue.filter(p -> p.getCategory().equals("Digital"))
catalogue.filter(Product::isAvailable)
```

---

## 📦 Order Lifecycle

```
PENDING ──► (checkout) ──► PAID ──► (ship) ──► SHIPPED
   │                         │
   └──────► (cancel) ────────┴──────────────► CANCELLED
```

- `checkout()` validates stock → charges payment → reduces stock → notifies observers
- `cancel()` restores stock if order was PAID, then notifies observers
- `ship()` is triggered by Admin — notifies observers with shipping confirmation

---

## 🔍 Exception Handling

| Exception | Triggered When |
|---|---|
| `InvalidLoginException` | Wrong username or password |
| `EmptyCartException` | Buyer tries to place order with empty cart |
| `OutOfStockException` | Product has no available stock during add-to-cart or checkout |
| `PaymentFailedException` | Payment strategy rejects the transaction |
| `OrderNotFoundException` | Order or product lookup by ID fails |

---

## 🚚 Shipping Cost Logic

| Product Type | StandardShipping | ExpressShipping |
|---|---|---|
| Physical only | €2.50 × total kg | €15.00 flat |
| Digital only | €0.00 | €0.00 |
| Mixed | €2.50 × physical kg only | €15.00 flat |

---

## 📌 Notes

- The system runs entirely in-memory — no database or file I/O.
- `OrderItem` snapshots the price at purchase time so price changes after ordering never affect existing orders.
- `AdminLogger` uses `LocalDateTime.now()` for precise audit timestamps.
- `Catalogue.filter()` uses `java.util.function.Predicate<T>` — no need to define the interface manually.

created by Georgios Foteinopoulos. Athens 2026.