package be.kdg.sa.deliveryservice.infrastructure.persistence.payout.jpa;

import be.kdg.sa.deliveryservice.domain.Money;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import be.kdg.sa.deliveryservice.domain.payout.Payout;
import be.kdg.sa.deliveryservice.domain.payout.PayoutId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payouts")
public class JpaPayoutEntity {

    @Id
    private UUID id;

    @Column(name = "assignment_id", nullable = false, updatable = false)
    private UUID assignmentId;

    @Column(name = "courier_id", nullable = false, updatable = false)
    private UUID courierId;

    @Column(name = "paid_at", nullable = false, updatable = false)
    private Instant paidAt;

    @Column(nullable = false, updatable = false)
    private BigDecimal amount;

    protected JpaPayoutEntity() { } // For JPA

    public JpaPayoutEntity(
            UUID id,
            UUID assignmentId,
            UUID courierId,
            Instant paidAt,
            BigDecimal amount
    ) {
        this.id = id;
        this.assignmentId = assignmentId;
        this.courierId = courierId;
        this.paidAt = paidAt;
        this.amount = amount;
    }

    // Mapping methods

    public static JpaPayoutEntity fromDomain(Payout payout){
        return new JpaPayoutEntity(
                payout.id().value(),
                payout.assignmentId().value(),
                payout.courierId().value(),
                payout.paidAt(),
                payout.amount().amount()
        );
    }

    public Payout toDomain() {
        return new Payout(
                new PayoutId(this.id),
                new AssignmentId(this.assignmentId),
                new CourierId(this.courierId),
                this.paidAt,
                new Money(this.amount)
        );
    }

}
