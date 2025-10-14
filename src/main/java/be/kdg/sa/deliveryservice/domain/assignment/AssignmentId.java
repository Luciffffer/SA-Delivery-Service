package be.kdg.sa.deliveryservice.domain.assignment;

import java.util.UUID;

public record AssignmentId(
        UUID value
) {
    public static AssignmentId create() {
        return new AssignmentId(UUID.randomUUID());
    }
}
