package interfaces;

import models.Order;

public interface OrderObserver {
    void onOrderPlaced(Order order);

    void onOrderShipped(Order order);

    void onOrderCancelled(Order order);
}
