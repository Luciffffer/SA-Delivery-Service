package be.kdg.sa.deliveryservice.application;

import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.exceptions.ServiceUnavailableException;
import be.kdg.sa.deliveryservice.infrastructure.client.OrderServiceClient;
import be.kdg.sa.deliveryservice.infrastructure.client.dto.OrderCustomerInfoDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceFacade {

    private final OrderServiceClient orders;

    public OrderServiceFacade(final OrderServiceClient orders) {
        this.orders = orders;
    }

    @CircuitBreaker(name = "orderService", fallbackMethod = "getCustomerInfoByAssignmentIdFallback")
    @Retry(name = "orderService")
    public OrderCustomerInfoDto getCustomerInfoByAssignmentId(AssignmentId id) {
        return orders.getCustomerInfoByOrderId(id.value());
    }

    // Fallbacks

    private OrderCustomerInfoDto getCustomerInfoByAssignmentIdFallback(AssignmentId id, Throwable t) {
        throw new ServiceUnavailableException("order service", t);
    }

}
