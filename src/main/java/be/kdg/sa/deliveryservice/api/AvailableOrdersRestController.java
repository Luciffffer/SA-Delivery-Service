package be.kdg.sa.deliveryservice.api;

import be.kdg.sa.deliveryservice.domain.AvailableOrderDto;
import be.kdg.sa.deliveryservice.domain.order.AvailableOrdersProjection;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@RequestMapping("/api/orders")
public class AvailableOrdersRestController {

    private final AvailableOrdersProjection availableOrdersProjection;

    public AvailableOrdersRestController(AvailableOrdersProjection availableOrdersProjection) {
        this.availableOrdersProjection = availableOrdersProjection;
    }

    @GetMapping("/available")
    public Collection<AvailableOrderDto> getAvailableOrders() {
        return availableOrdersProjection.list();
    }
}
