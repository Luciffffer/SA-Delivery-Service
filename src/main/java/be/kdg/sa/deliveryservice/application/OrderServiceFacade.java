package be.kdg.sa.deliveryservice.application;

import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.exceptions.ServiceUnavailableException;
import be.kdg.sa.deliveryservice.infrastructure.client.OrderServiceClient;
import be.kdg.sa.deliveryservice.infrastructure.client.dto.OrderCustomerInfoDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceFacade {

    private final OrderServiceClient orders;
    private static final Logger log = LoggerFactory.getLogger(OrderServiceFacade.class);


    public OrderServiceFacade(final OrderServiceClient orders) {
        this.orders = orders;
    }

    @CircuitBreaker(name = "orderService", fallbackMethod = "getCustomerInfoByAssignmentIdFallback")
    @Retry(name = "orderService")
    public OrderCustomerInfoDto getCustomerInfoByAssignmentId(AssignmentId id) {
        log.debug("Fetching customer info for order id {}", id.value());
        var customerInfo = orders.getCustomerInfoByOrderId(id.value());
        log.info("Fetched customer info for order id {}: {}", id.value(), customerInfo);
        return customerInfo;
    }

    // Fallbacks

    private OrderCustomerInfoDto getCustomerInfoByAssignmentIdFallback(AssignmentId id, Throwable t) {
        throw new ServiceUnavailableException("order service", t);
    }
}