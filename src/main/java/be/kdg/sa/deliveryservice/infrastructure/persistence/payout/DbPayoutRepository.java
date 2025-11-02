package be.kdg.sa.deliveryservice.infrastructure.persistence.payout;

import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import be.kdg.sa.deliveryservice.domain.payout.Payout;
import be.kdg.sa.deliveryservice.domain.payout.PayoutId;
import be.kdg.sa.deliveryservice.domain.payout.PayoutRepository;
import be.kdg.sa.deliveryservice.infrastructure.persistence.payout.jpa.JpaPayoutEntity;
import be.kdg.sa.deliveryservice.infrastructure.persistence.payout.jpa.JpaPayoutRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class DbPayoutRepository implements PayoutRepository {

    private final static Logger logger = LoggerFactory.getLogger(DbPayoutRepository.class);
    private final JpaPayoutRepository jpaPayoutRepository;

    public DbPayoutRepository(JpaPayoutRepository jpaPayoutRepository) {
        this.jpaPayoutRepository = jpaPayoutRepository;
    }

    // SELECT

    @Override
    public Optional<Payout> findById(PayoutId payoutId) {
        logger.debug("Retrieving Payout with id: {}", payoutId.value());
        try {
            return jpaPayoutRepository.findById(payoutId.value())
                    .map(JpaPayoutEntity::toDomain);
        } catch (Exception e) {
            logger.error("Error retrieving Payout with id: {}", payoutId.value(), e);
            throw e;
        }
    }

    @Override
    public List<Payout> findAll() {
        logger.debug("Retrieving all Payouts");
        try {
            return jpaPayoutRepository.findAll()
                    .stream()
                    .map(JpaPayoutEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error retrieving all Payouts", e);
            throw e;
        }
    }

    @Override
    public List<Payout> findByCourierId(CourierId courierId) {
        logger.debug("Retrieving Payouts for courier id: {}", courierId.value());
        try {
            return jpaPayoutRepository.findByCourierId(courierId.value())
                    .stream()
                    .map(JpaPayoutEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error retrieving Payouts for courier id: {}", courierId.value(), e);
            throw e;
        }
    }

    @Override
    public List<Payout> findByCourierIdAndDateRange(
            CourierId courierId,
            Instant startDate,
            Instant endDate) {
        logger.debug("Retrieving Payouts for courier id: {} between {} and {}", courierId.value(), startDate, endDate);
        try {
            return jpaPayoutRepository.findByCourierIdAndPaidAtBetween(courierId.value(), startDate, endDate)
                    .stream()
                    .map(JpaPayoutEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error retrieving Payouts for courier id: {} between {} and {}", courierId.value(), startDate, endDate, e);
            throw e;
        }
    }

    @Override
    public List<Payout> findByDateRange(Instant start, Instant end) {
        try {
            logger.debug("Retrieving Payouts between {} and {}", start, end);
            return jpaPayoutRepository.findByPaidAtBetween(start, end)
                    .stream()
                    .map(JpaPayoutEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error retrieving Payouts between {} and {}", start, end, e);
            throw e;
        }
    }

    // INSERT / UPDATE

    @Override
    public void save(Payout payout) {
        logger.debug("Saving Payout {}", payout);
        try {
            jpaPayoutRepository.save(JpaPayoutEntity.fromDomain(payout));
            logger.info("saved payout with id {}.", payout.id().value());
        } catch (Exception e) {
            logger.error("Error saving Payout with id {}: {}", payout.id().value(), e.getMessage());
        }
    }

    // DELETE

    @Override
    public void delete(Payout payout) {
        logger.debug("Deleting Payout {}", payout);
        try {
            jpaPayoutRepository.delete(JpaPayoutEntity.fromDomain(payout));
            logger.info("deleted payout with id {}.", payout.id().value());
        } catch (Exception e) {
            logger.error("Error deleting Payout with id {}: {}", payout.id().value(), e.getMessage());
        }
    }

}
