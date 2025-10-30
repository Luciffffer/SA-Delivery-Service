package be.kdg.sa.deliveryservice.application.assignment.messaging;

import be.kdg.sa.deliveryservice.api.assignment.dto.AddressDto;
import be.kdg.sa.deliveryservice.application.OrderServiceFacade;
import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentRepository;
import be.kdg.sa.deliveryservice.infrastructure.client.dto.OrderCustomerInfoDto;
import be.kdg.sa.deliveryservice.infrastructure.messaging.events.OrderAcceptedMessagingEvent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderMessageEventHandlerImplTest {

    @Mock
    private AssignmentRepository assignments;

    @Mock
    private OrderServiceFacade orders;

    @InjectMocks
    private OrderMessageEventHandlerImpl sut;

    @Test
    void shouldHandleOrderPreparingEvent() {
        // Arrange
        final AssignmentId assignmentId = AssignmentId.create();
        final Address pickupAddress = new Address("Street 1", "City", "2222", "1234", "Belgium");
        final Address deliveryAddress = new Address("Street 2", "City", "3333", "5678", "Belgium");

        Assignment assignment = new Assignment(assignmentId, "Test Restaurant", pickupAddress, "Jef", deliveryAddress);

        given(assignments.findById(assignmentId)).willReturn(Optional.of(assignment));

        // Act
        sut.handleOrderPreparing(assignmentId);

        // Assert
        verify(assignments, times(1)).findById(assignmentId);

        ArgumentCaptor<Assignment> argumentCaptor
                = ArgumentCaptor.forClass(Assignment.class);


        verify(assignments, times(1)).save(argumentCaptor.capture());

        assertEquals(assignmentId, argumentCaptor.getValue().getId());
        assertNotNull(argumentCaptor.getValue().getPreparingAt(), "Assignment should have preparingAt set");
    }

    @Test
    void shouldNotHandleOrderPreparingEventWhenAssignmentNotFound() {
        // Arrange
        final AssignmentId assignmentId = AssignmentId.create();

        given(assignments.findById(assignmentId)).willReturn(Optional.empty());

        // Act & Assert
        Assertions.assertThrows(IllegalStateException.class, () -> sut.handleOrderPreparing(assignmentId));
    }

    @Test
    void shouldHandleOrderReadyForPickupEvent() {
        // Arrange
        final AssignmentId assignmentId = AssignmentId.create();
        final Address pickupAddress = new Address("Street 1", "City", "2222", "1234", "Belgium");
        final Address deliveryAddress = new Address("Street 2", "City", "3333", "5678", "Belgium");

        Assignment assignment = new Assignment(assignmentId, "Test Restaurant", pickupAddress, "Jef", deliveryAddress);

        given(assignments.findById(assignmentId)).willReturn(Optional.of(assignment));

        // Act
        sut.handleOrderReadyForPickup(assignmentId);

        // Assert
        verify(assignments, times(1)).findById(assignmentId);

        ArgumentCaptor<Assignment> argumentCaptor
                = ArgumentCaptor.forClass(Assignment.class);

        verify(assignments, times(1)).save(argumentCaptor.capture());
        assertEquals(assignmentId, argumentCaptor.getValue().getId());
        assertNotNull(argumentCaptor.getValue().getReadyForPickUpAt(), "Assignment should have readyForPickupAt set");
    }

    @Test
    void shouldNotHandleOrderReadyForPickupEventWhenAssignmentNotFound() {
        // Arrange
        final AssignmentId assignmentId = AssignmentId.create();

        given(assignments.findById(assignmentId)).willReturn(Optional.empty());

        // Act & Assert
        Assertions.assertThrows(IllegalStateException.class, () -> sut.handleOrderReadyForPickup(assignmentId));
    }

    @Test
    void shouldHandleOrderAcceptedEvent() {
        // Arrange
        final AssignmentId assignmentId = AssignmentId.create();
        final OrderCustomerInfoDto customerInfoDto = new OrderCustomerInfoDto(
                "Jef",
                new AddressDto("Kerkstraat", "45", "Antwerp", "2000", "Belgium")
        );

        final OrderAcceptedMessagingEvent event = new OrderAcceptedMessagingEvent(
                assignmentId.value().toString(),
                UUID.randomUUID().toString(),
                "Chez Gourmet",
                "Rue de la Loi",
                "15B",
                "Brussels",
                "1000",
                "Belgium"
        );

        given(orders.getCustomerInfoByAssignmentId(new AssignmentId(event.getOrderId()))).willReturn(customerInfoDto);

        // Act
        sut.handleOrderAccepted(event);

        // Assert

        ArgumentCaptor<Assignment> argumentCaptor
                = ArgumentCaptor.forClass(Assignment.class);

        verify(assignments, times(1)).save(argumentCaptor.capture());
        assertThat(argumentCaptor.getValue().getState()).isEqualTo("OPEN");
        assertThat(argumentCaptor.getValue().getRestaurantName()).isEqualTo("Chez Gourmet");
        assertThat(argumentCaptor.getValue().getPickupAddress().street()).isEqualTo("Rue de la Loi");
        assertThat(argumentCaptor.getValue().getPickupAddress().number()).isEqualTo("15B");
        assertThat(argumentCaptor.getValue().getPickupAddress().city()).isEqualTo("Brussels");
        assertThat(argumentCaptor.getValue().getPickupAddress().postalCode()).isEqualTo("1000");
        assertThat(argumentCaptor.getValue().getPickupAddress().country()).isEqualTo("Belgium");
        assertThat(argumentCaptor.getValue().getCustomerName()).isEqualTo("Jef");
        assertThat(argumentCaptor.getValue().getDropOffAddress().street()).isEqualTo("Kerkstraat");
        assertThat(argumentCaptor.getValue().getDropOffAddress().number()).isEqualTo("45");
        assertThat(argumentCaptor.getValue().getDropOffAddress().city()).isEqualTo("Antwerp");
        assertThat(argumentCaptor.getValue().getDropOffAddress().postalCode()).isEqualTo("2000");
        assertThat(argumentCaptor.getValue().getDropOffAddress().country()).isEqualTo("Belgium");
    }

    @Test
    void shouldRetryWhenOrderServiceUnavailable() {
        // Arrange
        final OrderAcceptedMessagingEvent event = new OrderAcceptedMessagingEvent(
                UUID.randomUUID().toString(),
                UUID.randomUUID().toString(),
                "Chez Gourmet",
                "Rue de la Loi",
                "15B",
                "Brussels",
                "1000",
                "Belgium"
        );

        given(orders.getCustomerInfoByAssignmentId(any())).willThrow(new RuntimeException("Order service down"));

        // Act + Assert
        assertThatThrownBy(() -> sut.handleOrderAccepted(event))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Order service down");

        verify(assignments, never()).save(any());
    }
}