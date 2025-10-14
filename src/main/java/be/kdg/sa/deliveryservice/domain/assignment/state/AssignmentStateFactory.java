package be.kdg.sa.deliveryservice.domain.assignment.state;

public abstract class AssignmentStateFactory {
    public static AssignmentState fromString(String stateName) {
        return switch (stateName) {
            case "OPEN" -> new OpenState();
            case "CLAIMED" -> new ClaimedState();
            case "PICKED_UP" -> new PickedUpState();
            case "DELIVERED" -> new DeliveredState();
            default -> throw new IllegalArgumentException("Unknown state: " + stateName);
        };
    }
}
