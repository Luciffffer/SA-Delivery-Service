package be.kdg.sa.deliveryservice.application.payout;

import be.kdg.sa.deliveryservice.domain.payout.Payout;

import java.time.LocalDate;
import java.util.List;

public interface PayoutReportService {
    byte[] generateReport(List<Payout> payouts, LocalDate startDate, LocalDate endDate);
}
