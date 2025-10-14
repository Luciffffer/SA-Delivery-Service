package be.kdg.sa.deliveryservice.infrastructure.client;

import be.kdg.sa.deliveryservice.infrastructure.client.dto.OrderCustomerInfoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(
        name = "order-service",
        url = "${order-service.url}"
)
public interface OrderServiceClient {

    @GetMapping("/api/orders/{id}/customer")
    OrderCustomerInfoDto getCustomerInfoByOrderId(@PathVariable("id") UUID orderId);

}
