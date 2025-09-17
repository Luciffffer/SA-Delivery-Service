package be.kdg.sa.deliveryservice.domain.state;

public class CancelledState implements AssignmentState {
    @Override
    public String name() { return "CANCELLED"; }

    @Override
    public void cancel(be.kdg.sa.deliveryservice.domain.DeliveryAssignment ctx, java.time.Instant when) {
        // already cancelled
    }

    @Override
    public void markReadyForPickup(be.kdg.sa.deliveryservice.domain.DeliveryAssignment ctx, java.time.Instant when) {
        throw new IllegalStateException("Cannot mark ready for pickup after cancellation");
    }

    @Override
    public void markPickedUp(be.kdg.sa.deliveryservice.domain.DeliveryAssignment ctx, java.time.Instant when) {
        throw new IllegalStateException("Cannot pick up after cancellation");
    }

    @Override
    public void markDelivered(be.kdg.sa.deliveryservice.domain.DeliveryAssignment ctx, java.time.Instant when) {
        throw new IllegalStateException("Cannot deliver after cancellation");
    }
}
