package be.kdg.sa.deliveryservice.application.assignment;

import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.DomainEventPublisher;
import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentRepository;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import be.kdg.sa.deliveryservice.domain.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @InjectMocks
    private AssignmentService assignmentService;

    @Test
    void shouldGetAllOpenAssignments() {
        // Arrange

        final AssignmentId assignmentId = AssignmentId.create();
        final Address pickupAddress = new Address("Street 1", "City", "2222", "1234", "Belgium");
        final Address deliveryAddress = new Address("Street 2", "City", "3333", "5678", "Belgium");

        final Assignment assignment1 = new Assignment(assignmentId,
                "Test Restaurant",
                pickupAddress,
                "Jef",
                deliveryAddress);

        final Assignment assignment2 = new Assignment(AssignmentId.create(),
                "Another Restaurant",
                pickupAddress,
                "Jan",
                deliveryAddress);


        given(assignmentRepository.findAllOpenAssignments()).willReturn(List.of(assignment1, assignment2));

        // Act
        List<Assignment> openAssignments = assignmentService.getAllOpenAssignments();

        // Assert
        assertEquals(2, openAssignments.size());
        assertTrue(openAssignments.contains(assignment1));
        assertTrue(openAssignments.contains(assignment2));
    }

    @Test
    void shouldGetActiveAssignmentsForCourier() {
        // Arrange
        final CourierId courierId = new CourierId(UUID.randomUUID());

        final AssignmentId assignmentId1 = AssignmentId.create();
        final Address pickupAddress1 = new Address("Street 1", "City", "2222", "1234", "Belgium");
        final Address deliveryAddress1 = new Address("Street 2", "City", "3333", "5678", "Belgium");

        final Assignment assignment1 = new Assignment(assignmentId1,
                "Test Restaurant",
                pickupAddress1,
                "Jef",
                deliveryAddress1);


        given(assignmentRepository.findActiveAssignmentForCourier(courierId)).willReturn(Optional.of(assignment1));

        // Act
        Assignment activeAssignmentForCourier = assignmentService.getActiveAssignmentForCourier(courierId);

        // Assert
        assertNotNull(activeAssignmentForCourier);
        assertEquals(assignment1, activeAssignmentForCourier);
    }

    @Test
    void shouldThrowWhenNoActiveAssignmentForCourier() {
        // Arrange
        final CourierId courierId = new CourierId(UUID.randomUUID());

        given(assignmentRepository.findActiveAssignmentForCourier(courierId)).willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> assignmentService.getActiveAssignmentForCourier(courierId));
    }

    @Test
    void shouldGetAssignmentByAssignmentId() {
        // Arrange
        final AssignmentId assignmentId = AssignmentId.create();
        final Address pickupAddress = new Address("Street 1", "City", "2222", "1234", "Belgium");
        final Address deliveryAddress = new Address("Street 2", "City", "3333", "5678", "Belgium");

        final Assignment assignment = new Assignment(assignmentId,
                "Test Restaurant",
                pickupAddress,
                "Jef",
                deliveryAddress);

        given(assignmentRepository.findById(assignmentId)).willReturn(Optional.of(assignment));

        // Act
        Assignment foundAssignment = assignmentService.getAssignment(assignmentId);

        // Assert
        assertNotNull(foundAssignment);
        assertEquals(assignment, foundAssignment);
    }

    @Test
    void shouldThrowWhenAssignmentNotFoundById() {
        // Arrange
        final AssignmentId assignmentId = AssignmentId.create();

        given(assignmentRepository.findById(assignmentId)).willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> assignmentService.getAssignment(assignmentId));
    }

    @Test
    void shouldClaimAssignment() {
        // Arrange
        final AssignmentId assignmentId = AssignmentId.create();
        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Address pickupAddress = new Address("Street 1", "City", "2222", "1234", "Belgium");
        final Address deliveryAddress = new Address("Street 2", "City", "3333", "5678", "Belgium");

        final Assignment assignment = new Assignment(assignmentId,
                "Test Restaurant",
                pickupAddress,
                "Jef",
                deliveryAddress);

        given(assignmentRepository.findById(assignmentId)).willReturn(Optional.of(assignment));

        // Act
        assignmentService.claim(assignmentId, courierId);

        // Assert
        assertEquals(courierId, assignment.getCourierId());
        assertEquals("CLAIMED", assignment.getState());
    }

    @Test
    void shouldThrowWhenCourierAlreadyHasActiveAssignmentWhenClaiming() {
        // Arrange
        final AssignmentId assignmentIdToClaim = AssignmentId.create();
        final CourierId courierId = new CourierId(UUID.randomUUID());

        // Mock the repository methods
        given(assignmentRepository.existsActiveAssignmentForCourier(courierId)).willReturn(true);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> assignmentService.claim(assignmentIdToClaim, courierId));
    }

    @Test
    void shouldCancelAssignment() {
        // Arrange
        final AssignmentId assignmentId = AssignmentId.create();
        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Address pickupAddress = new Address("Street 1", "City", "2222", "1234", "Belgium");
        final Address deliveryAddress = new Address("Street 2", "City", "3333", "5678", "Belgium");

        final Assignment assignment = new Assignment(
                assignmentId,
                "Test Restaurant",
                pickupAddress,
                "Jef",
                deliveryAddress
        );

        // Simulate the courier having already claimed it
        assignment.claim(courierId);

        // Stub the repository method that the service actually uses
        given(assignmentRepository.findActiveAssignmentForCourier(courierId))
                .willReturn(Optional.of(assignment));

        // Act
        assignmentService.cancel(courierId);

        // Assert
        assertNull(assignment.getCourierId());
        assertEquals("OPEN", assignment.getState());
    }

    @Test
    void shouldThrowWhenCancellingWithoutActiveAssignment() {
        // Arrange
        final CourierId courierId = new CourierId(UUID.randomUUID());

        // Mock the repository method to return empty
        given(assignmentRepository.findActiveAssignmentForCourier(courierId))
                .willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> assignmentService.cancel(courierId));
    }

    @Test
    void shouldPickUpOrder() {
        // Arrange
        final AssignmentId assignmentId = AssignmentId.create();
        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Address pickupAddress = new Address("Street 1", "City", "2222", "1234", "Belgium");
        final Address deliveryAddress = new Address("Street 2", "City", "3333", "5678", "Belgium");

        final Assignment assignment = new Assignment(assignmentId,
                "Test Restaurant",
                pickupAddress,
                "Jef",
                deliveryAddress);

        // Simulate the courier having already claimed it
        assignment.claim(courierId);
        assignment.markPreparing();
        assignment.markReadyForPickup();

        given(assignmentRepository.findActiveAssignmentForCourier(courierId))
                .willReturn(Optional.of(assignment));

        // Act
        assignmentService.pickup(courierId);

        // Assert
        assertEquals("PICKED_UP", assignment.getState());
    }

    @Test
    void shouldThrowWhenPickingUpWithoutActiveAssignment() {
        // Arrange
        final CourierId courierId = new CourierId(UUID.randomUUID());

        // Mock the repository method to return empty
        given(assignmentRepository.findActiveAssignmentForCourier(courierId))
                .willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> assignmentService.pickup(courierId));
    }

    @Test
    void shouldDeliverOrder() {
        // Arrange
        final AssignmentId assignmentId = AssignmentId.create();
        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Address pickupAddress = new Address("Street 1", "City", "2222", "1234", "Belgium");
        final Address deliveryAddress = new Address("Street 2", "City", "3333", "5678", "Belgium");

        final Assignment assignment = new Assignment(assignmentId,
                "Test Restaurant",
                pickupAddress,
                "Jef",
                deliveryAddress);

        // Simulate the courier having already claimed and picked it up
        assignment.claim(courierId);
        assignment.markPreparing();
        assignment.markReadyForPickup();
        assignment.pickUpOrder();

        given(assignmentRepository.findActiveAssignmentForCourier(courierId))
                .willReturn(Optional.of(assignment));

        // Act
        assignmentService.deliver(courierId);

        // Assert
        assertEquals("DELIVERED", assignment.getState());
    }

    @Test
    void shouldThrowWhenDeliveringWithoutActiveAssignment() {
        // Arrange
        final CourierId courierId = new CourierId(UUID.randomUUID());

        // Mock the repository method to return empty
        given(assignmentRepository.findActiveAssignmentForCourier(courierId))
                .willReturn(Optional.empty());
        
        // Act & Assert

        assertThrows(NotFoundException.class, () -> assignmentService.deliver(courierId));
    }
}