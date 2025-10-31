package be.kdg.sa.deliveryservice.domain.assignment.state;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentStateFactoryTest {

    @Test
    void shouldReturnOpenStateFromString() {
        // Arrange
        String stateString = "OPEN";

        // Act
        AssignmentState state = AssignmentStateFactory.fromString(stateString);

        // Assert
        assertInstanceOf(OpenState.class, state);
        assertEquals("OPEN", state.name());
    }

    @Test
    void shouldReturnClaimedStateFromString() {
        // Arrange
        String stateString = "CLAIMED";

        // Act
        AssignmentState state = AssignmentStateFactory.fromString(stateString);

        // Assert
        assertInstanceOf(ClaimedState.class, state);
        assertEquals("CLAIMED", state.name());
    }

    @Test
    void shouldReturnPickedUpStateFromString() {
        // Arrange
        String stateString = "PICKED_UP";

        // Act
        AssignmentState state = AssignmentStateFactory.fromString(stateString);

        // Assert
        assertInstanceOf(PickedUpState.class, state);
        assertEquals("PICKED_UP", state.name());
    }

    @Test
    void shouldReturnDeliveredStateFromString() {
        // Arrange

        String stateString = "DELIVERED";

        // Act

        AssignmentState state = AssignmentStateFactory.fromString(stateString);

        // Assert

        assertInstanceOf(DeliveredState.class, state);
        assertEquals("DELIVERED", state.name());
    }

    @Test
    void shouldThrowExceptionForInvalidStateString() {
        // Arrange

        String invalidStateString = "INVALID_STATE";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            AssignmentStateFactory.fromString(invalidStateString);
        });
    }
}