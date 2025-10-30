package be.kdg.sa.deliveryservice.domain.assignment;

import be.kdg.sa.deliveryservice.domain.Address;
import be.kdg.sa.deliveryservice.domain.assignment.events.OrderDeliveredEvent;
import be.kdg.sa.deliveryservice.domain.assignment.events.OrderPickedUpEvent;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentTest {

    // Open assignment tests

    @Test
    void shouldClaimOpenAssignment() {

        // Arrange

        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Assignment assignment = createOpenAssignment();

        // Act

        assignment.claim(courierId);

        // Assert
        assertEquals("CLAIMED", assignment.getState(), "Assignment state should be CLAIMED");
        assertEquals(courierId, assignment.getCourierId(), "Courier ID should match the claimed courier ID");
        assertNotNull(assignment.getClaimedAt(), "Claimed timestamp should be set");
    }

    @Test
    void shouldNotCancelOpenAssignment() {

        // Arrange

        final Assignment assignment = createOpenAssignment();

        // Act + Assert
        assertThrows(IllegalStateException.class, assignment::cancel, "Should throw IllegalStateException when trying to cancel an open assignment");
    }

    @Test
    void shouldNotPickupOpenAssignment() {

        // Arrange

        final Assignment assignment = createOpenAssignment();

        // Act + Assert

        assertThrows(IllegalStateException.class, assignment::pickUpOrder, "Should throw IllegalStateException when trying to pick up an open assignment");
    }

    @Test
    void shouldNotDeliverOpenAssignment() {

        // Arrange

        Assignment assignment = createOpenAssignment();

        // Act + Assert
        assertThrows(IllegalStateException.class, assignment::deliverOrder, "Should throw IllegalStateException when trying to deliver an open assignment");
    }


    // Claimed state tests


    @Test
    void shouldNotClaimWhenAlreadyClaimed() {

        // Arrange

        final CourierId firstCourierId = new CourierId(UUID.randomUUID());
        final CourierId secondCourierId = new CourierId(UUID.randomUUID());

        final Assignment assignment = createOpenAssignment();

        assignment.claim(firstCourierId);

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> {
            assignment.claim(secondCourierId);
        }, "Should throw IllegalStateException when trying to claim an already claimed assignment");
    }

    @Test
    void shouldCancelWhenClaimed() {

        // Arrange

        final CourierId courierId = new CourierId(UUID.randomUUID());

        final Assignment assignment = createOpenAssignment();

        assignment.claim(courierId);

        // Act

        assignment.cancel();

        // Assert
        assertEquals("OPEN", assignment.getState(), "Assignment state should be OPEN after cancellation");
        assertNull(assignment.getCourierId(), "Courier ID should be null after cancellation");
        assertNull(assignment.getClaimedAt(), "Claimed timestamp should be null after cancellation");
    }

    @Test
    void shouldPickupClaimedWhenReadyForPickup() {

        // Arrange

        final CourierId courierId = new CourierId(UUID.randomUUID());

        final Assignment assignment = createOpenAssignment();

        assignment.claim(courierId);
        assignment.markReadyForPickup();

        // Act

        assignment.pickUpOrder();

        // Assert
        assertEquals("PICKED_UP", assignment.getState(), "Assignment state should be PICKED_UP");
        assertNotNull(assignment.getPickedUpAt(), "Picked up timestamp should be set");
        assertEquals(1, assignment.getDomainEvents().size(), "There should be 1 domain event after pickup");
        assertInstanceOf(OrderPickedUpEvent.class, assignment.getDomainEvents().getFirst(), "Domain event should be OrderPickedUpEvent");
    }

    @Test
    void shouldNotPickupClaimedWhenNotReadyForPickup() {

        // Arrange

        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Assignment assignment = createOpenAssignment();

        assignment.claim(courierId);

        // Act + Assert
        assertThrows(IllegalStateException.class, assignment::pickUpOrder, "Should throw IllegalStateException when trying to pick up an assignment that is not ready for pickup");
    }

    @Test
    void shouldNotDeliverClaimed() {
        // Arrange

        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Assignment assignment = createOpenAssignment();

        assignment.claim(courierId);

        // Act + Assert
        assertThrows(IllegalStateException.class, assignment::deliverOrder, "Should throw IllegalStateException when trying to deliver an assignment that has not been picked up");
    }

    // Picked up state tests

    @Test
    void shouldNotCancelWhenPickedUp() {

        // Arrange

        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Assignment assignment = createOpenAssignment();

        assignment.claim(courierId);
        assignment.markReadyForPickup();
        assignment.pickUpOrder();

        // Act + Assert
        assertThrows(IllegalStateException.class, assignment::cancel, "Should throw IllegalStateException when trying to cancel an assignment that has been picked up");
    }

    @Test
    void shouldDeliverWhenPickedUp() {

        // Arrange

        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Assignment assignment = createOpenAssignment();

        assignment.claim(courierId);
        assignment.markReadyForPickup();
        assignment.pickUpOrder();

        // Act

        assignment.deliverOrder();

        // Assert
        assertEquals("DELIVERED", assignment.getState(), "Assignment state should be DELIVERED");
        assertNotNull(assignment.getDeliveredAt(), "Delivered timestamp should be set");
        assertEquals(2, assignment.getDomainEvents().size(), "There should be 2 domain events after delivery");
        assertInstanceOf(OrderDeliveredEvent.class, assignment.getDomainEvents().get(1), "Domain event should be OrderDeliveredEvent");
    }

    @Test
    void shouldNotClaimWhenPickedUp() {

        // Arrange

        final CourierId firstCourierId = new CourierId(UUID.randomUUID());
        final CourierId secondCourierId = new CourierId(UUID.randomUUID());
        final Assignment assignment = createOpenAssignment();

        assignment.claim(firstCourierId);
        assignment.markReadyForPickup();
        assignment.pickUpOrder();

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> {
            assignment.claim(secondCourierId);
        }, "Should throw IllegalStateException when trying to claim an assignment that has been picked up");
    }

    @Test
    void pickedUpAssignmentWhenAlreadyPickedUpShouldDoNothing() {

        // Arrange

        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Assignment assignment = createOpenAssignment();

        assignment.claim(courierId);
        assignment.markReadyForPickup();
        assignment.pickUpOrder();

        var pickedUpAtBefore = assignment.getPickedUpAt();

        // Act

        assignment.pickUpOrder();

        // Assert
        assertEquals(pickedUpAtBefore, assignment.getPickedUpAt(), "Picked up timestamp should remain unchanged");
        assertEquals("PICKED_UP", assignment.getState(), "Assignment state should remain PICKED_UP");
    }

    // Delivered state tests

    @Test
    void shouldNotCancelWhenDelivered() {

        // Arrange

        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Assignment assignment = createOpenAssignment();

        assignment.claim(courierId);
        assignment.markReadyForPickup();
        assignment.pickUpOrder();
        assignment.deliverOrder();

        // Act + Assert
        assertThrows(IllegalStateException.class, assignment::cancel, "Should throw IllegalStateException when trying to cancel an assignment that has been delivered");
    }

    @Test
    void pickupWhenAlreadyDeliveredShouldDoNothing() {

        // Arrange

        final CourierId courierId = new CourierId(UUID.randomUUID());
        final Assignment assignment = createOpenAssignment();

        assignment.claim(courierId);
        assignment.markReadyForPickup();
        assignment.pickUpOrder();
        assignment.deliverOrder();

        // Act
        var deliveredAtBefore = assignment.getDeliveredAt();
        assignment.pickUpOrder();

        // Assert
        assertEquals(deliveredAtBefore, assignment.getDeliveredAt(), "Delivered timestamp should remain unchanged");
        assertEquals("DELIVERED", assignment.getState(), "Assignment state should remain DELIVERED");
    }

    @Test
    void deliverWhenAlreadyDeliveredShouldDoNothing() {

        // Arrange

        final CourierId courierId = new CourierId(UUID.randomUUID());

        final Assignment assignment = createOpenAssignment();

        assignment.claim(courierId);
        assignment.markReadyForPickup();
        assignment.pickUpOrder();
        assignment.deliverOrder();

        // Act
        var deliveredAtBefore = assignment.getDeliveredAt();
        assignment.deliverOrder();

        // Assert
        assertEquals(deliveredAtBefore, assignment.getDeliveredAt(), "Delivered timestamp should remain unchanged");
        assertEquals("DELIVERED", assignment.getState(), "Assignment state should remain DELIVERED");
    }

    @Test
    void claimWhenAlreadyDeliveredShouldThrowException() {

        // Arrange

        final CourierId firstCourierId = new CourierId(UUID.randomUUID());
        final CourierId secondCourierId = new CourierId(UUID.randomUUID());
        final Assignment assignment = createOpenAssignment();

        assignment.claim(firstCourierId);
        assignment.markReadyForPickup();
        assignment.pickUpOrder();
        assignment.deliverOrder();

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> {
            assignment.claim(secondCourierId);
        }, "Should throw IllegalStateException when trying to claim an assignment that has been delivered");
    }


    // extra tests

    @Test
    void shouldMarkAssignmentAsPreparing() {
        // Arrange
        final Assignment assignment = createOpenAssignment();

        // Act
        assignment.markPreparing();

        // Assert
        assertNotNull(assignment.getPreparingAt(), "Preparing timestamp should be set");
    }


    // Assignment helper methods

    private Assignment createOpenAssignment() {
        AssignmentId assignmentId = AssignmentId.create();
        Address pickupAddress = new Address("Groenplaats", "10", "2000", "Antwerp", "Belgium");
        Address deliveryAddress = new Address("Pothoekstraat", "125", "2060", "Antwerp", "Belgium");
        return new Assignment(assignmentId, "Test Restaurant", pickupAddress, "Jef", deliveryAddress);
    }
}