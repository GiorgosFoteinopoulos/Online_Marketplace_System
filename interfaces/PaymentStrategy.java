package interfaces;

import exceptions.PaymentFailedException;

public interface PaymentStrategy {

    boolean pay(double amount) throws PaymentFailedException;

    String getMethodName();
}