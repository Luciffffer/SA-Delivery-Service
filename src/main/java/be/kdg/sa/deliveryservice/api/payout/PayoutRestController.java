package be.kdg.sa.deliveryservice.api.payout;

import be.kdg.sa.deliveryservice.api.payout.dto.PayoutListResponse;
import be.kdg.sa.deliveryservice.api.security.AuthenticatedUserProvider;
import be.kdg.sa.deliveryservice.application.payout.PayoutService;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.io.FileNotFoundException;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/payouts")
public class PayoutRestController {

    private final PayoutService payouts;
    private final AuthenticatedUserProvider authenticatedUserProvider;


    public PayoutRestController(final PayoutService payouts, final AuthenticatedUserProvider authenticatedUserProvider) {
        this.payouts = payouts;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('driver')")
    public ResponseEntity<PayoutListResponse> getMyPayouts(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(
                PayoutListResponse.from(payouts.getPayoutsForCurrentDriver(
                        new CourierId(authenticatedUserProvider.getUserId()),
                        startDate,
                        endDate))
        );
    }

    @GetMapping("/report")
    //TODO: @PreAuthorize("hasRole('admin')")
    public ResponseEntity<byte[]> getPayoutReportForAllDrivers(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) throws FileNotFoundException {
        byte[] report = payouts.generatePayoutReportForAllDrivers(startDate, endDate);

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=payout_report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(report);
    }
}