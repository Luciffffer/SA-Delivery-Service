package be.kdg.sa.deliveryservice.infrastructure.persistence.payout.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface JpaPayoutRepository extends JpaRepository<JpaPayoutEntity, UUID> {

    // Find by courierId
    @Query("SELECT p FROM JpaPayoutEntity p WHERE p.courierId = :courierId")
    List<JpaPayoutEntity> findByCourierId(UUID courierId);

    // Find by courierId and paidAt between dates
    @Query("SELECT p FROM JpaPayoutEntity p WHERE p.courierId = :courierId AND p.paidAt BETWEEN :startDate AND :endDate")
    List<JpaPayoutEntity> findByCourierIdAndPaidAtBetween(
            UUID courierId,
            Instant startDate,
            Instant endDate
    );

    // Find by paidAt between dates
    @Query("SELECT p FROM JpaPayoutEntity p WHERE p.paidAt BETWEEN :start AND :end")
    List<JpaPayoutEntity> findByPaidAtBetween(Instant start, Instant end);
}