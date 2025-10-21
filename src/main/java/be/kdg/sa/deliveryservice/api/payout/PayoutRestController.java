package be.kdg.sa.deliveryservice.api.payout;

import be.kdg.sa.deliveryservice.api.payout.dto.PayoutListResponse;
import be.kdg.sa.deliveryservice.api.security.AuthenticatedUserProvider;
import be.kdg.sa.deliveryservice.application.payout.PayoutService;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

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
}