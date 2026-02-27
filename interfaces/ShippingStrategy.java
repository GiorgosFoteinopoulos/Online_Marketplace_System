package interfaces;

import models.Order;

public interface ShippingStrategy {

    String ship(Order order);

    double getCost(Order order);
}
