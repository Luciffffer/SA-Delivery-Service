package be.kdg.sa.deliveryservice.domain;

import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.events.OrderDeliveredEvent;
import be.kdg.sa.deliveryservice.domain.assignment.events.OrderPickedUpEvent;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import static org.mockito.ArgumentMatchers.any;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DomainEventPublisherTest {

    @Mock
    private ApplicationEventPublisher publisher;

    @InjectMocks
    private DomainEventPublisher sut;

    @Test
    void shouldPublishAndClearDomainEventsUsingRealAggregate() {
        // Arrange


        final AssignmentId assignmentId = AssignmentId.create();
        final Address pickupAddress = new Address("Street 1", "City", "2222", "1234", "Belgium");
        final Address deliveryAddress = new Address("Street 2", "City", "3333", "5678", "Belgium");

        Assignment assignment = new Assignment(
                assignmentId,
                "Test Restaurant",
                pickupAddress,
                "Jef",
                deliveryAddress
        );

        final CourierId courierId = new CourierId(UUID.randomUUID());
        assignment.claim(courierId);
        assignment.markReadyForPickup();
        assignment.pickUpOrder();
        assignment.deliverOrder();

        // Act
        sut.publishEvents(assignment);

        // Assert
        verify(publisher).publishEvent(any(OrderPickedUpEvent.class));
        verify(publisher).publishEvent(any(OrderDeliveredEvent.class));
        assertTrue(assignment.getDomainEvents().isEmpty());
    }
}