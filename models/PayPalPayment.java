package models;

import exceptions.PaymentFailedException;
import interfaces.PaymentStrategy;

public class PayPalPayment implements PaymentStrategy {

    private String email;

    public PayPalPayment(String email) {
        if (email == null || !email.contains("@"))
            throw new IllegalArgumentException("PayPal email address is invalid.");
        this.email = email;
    }

    @Override
    public boolean pay(double amount) throws PaymentFailedException {
        if (amount <= 0)
            throw new PaymentFailedException("Payment amount must be greater than 0.");

        System.out.printf("  🅿️  Charging €%.2f via PayPal (%s)...%n", amount, email);
        return true;
    }

    @Override
    public String getMethodName() {
        return "PayPal (" + email + ")";
    }

    public String getEmail() {
        return email;
    }
}
