package be.kdg.sa.deliveryservice.domain.state;

public class DeliveredState implements AssignmentState {
    @Override
    public String name() { return "DELIVERED"; }

    @Override
    public void cancel(be.kdg.sa.deliveryservice.domain.DeliveryAssignment ctx, java.time.Instant when) {
        throw new IllegalStateException("Cannot cancel after delivery");
    }

    @Override
    public void markReadyForPickup(be.kdg.sa.deliveryservice.domain.DeliveryAssignment ctx, java.time.Instant when) {
        // no-op
    }

    @Override
    public void markPickedUp(be.kdg.sa.deliveryservice.domain.DeliveryAssignment ctx, java.time.Instant when) {
        // no-op
    }

    @Override
    public void markDelivered(be.kdg.sa.deliveryservice.domain.DeliveryAssignment ctx, java.time.Instant when) {
        // already delivered
    }
}
