package be.kdg.sa.deliveryservice.domain.order;

import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.AvailableOrderDto;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AvailableOrdersProjection {
    private final Map<Long, AvailableOrderDto> available = new HashMap<>();

    public void add(long orderId, String restaurantName, Address restaurantAddress, long customerId) {
        available.put(orderId, new AvailableOrderDto(orderId, restaurantName, restaurantAddress, customerId));
    }

    public boolean contains(long orderId) {
        return available.containsKey(orderId);
    }

    public void remove(long orderId) {
        available.remove(orderId);
    }

    public List<AvailableOrderDto> list() {
        return List.copyOf(available.values());
    }
}

