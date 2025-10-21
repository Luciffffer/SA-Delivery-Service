package be.kdg.sa.deliveryservice.api.payout;

import be.kdg.sa.deliveryservice.api.payout.dto.PayoutDto;
import be.kdg.sa.deliveryservice.api.payout.dto.PayoutListResponse;
import be.kdg.sa.deliveryservice.application.payout.PayoutService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/payouts")
public class PayoutRestController {

    private final PayoutService payouts;

    public PayoutRestController(PayoutService payouts) {
        this.payouts = payouts;
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('driver')")
    public ResponseEntity<PayoutListResponse> getMyPayouts(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(
                PayoutListResponse.from(payouts.getPayoutsForCurrentDriver(startDate, endDate))
        );
    }

}
