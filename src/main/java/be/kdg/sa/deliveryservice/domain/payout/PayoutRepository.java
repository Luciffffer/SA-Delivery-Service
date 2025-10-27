package be.kdg.sa.deliveryservice.domain.payout;

import be.kdg.sa.deliveryservice.domain.EntityRepository;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public interface PayoutRepository extends EntityRepository<Payout, PayoutId> {
    List<Payout> findByCourierId(CourierId courierId);
    List<Payout> findByCourierIdAndDateRange(CourierId courierId, Instant startDate, Instant endDate);
    List<Payout> findByDateRange(Instant start, Instant end);
}
