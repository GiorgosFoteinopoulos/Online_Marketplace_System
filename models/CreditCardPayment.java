package models;

import exceptions.PaymentFailedException;
import interfaces.PaymentStrategy;

public class CreditCardPayment implements PaymentStrategy {

    private String cardNumber;
    private String cvv;

    public CreditCardPayment(String cardNumber, String cvv) {
        if (cardNumber == null || cardNumber.length() != 16 || !isAllDigits(cardNumber))
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        if (cvv == null || cvv.length() != 3 || !isAllDigits(cvv))
            throw new IllegalArgumentException("CVV must be exactly 3 digits.");

        this.cardNumber = cardNumber;
        this.cvv = cvv;
    }

    private boolean isAllDigits(String s) {
        for (char c : s.toCharArray()) {
            if (!Character.isDigit(c))
                return false;
        }
        return true;
    }

    @Override
    public boolean pay(double amount) throws PaymentFailedException {
        if (amount <= 0)
            throw new PaymentFailedException("Payment amount must be greater than 0.");

        System.out.printf("  💳 Charging €%.2f to card ending in %s...%n",
                amount, cardNumber.substring(12));
        return true;
    }

    @Override
    public String getMethodName() {
        return "Credit Card (ending " + cardNumber.substring(12) + ")";
    }

    public String getMaskedCardNumber() {
        return "**** **** **** " + cardNumber.substring(12);
    }
}
