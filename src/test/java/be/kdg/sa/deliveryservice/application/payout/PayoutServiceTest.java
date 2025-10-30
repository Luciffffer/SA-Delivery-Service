package be.kdg.sa.deliveryservice.application.payout;

import be.kdg.sa.deliveryservice.domain.Money;
import be.kdg.sa.deliveryservice.domain.assignment.Assignment;
import be.kdg.sa.deliveryservice.domain.assignment.AssignmentId;
import be.kdg.sa.deliveryservice.domain.courier.CourierId;
import be.kdg.sa.deliveryservice.domain.payout.Payout;
import be.kdg.sa.deliveryservice.domain.payout.PayoutRepository;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutContext;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutPolicy;
import be.kdg.sa.deliveryservice.domain.payout.strategy.PayoutPolicyFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PayoutServiceTest {
    @Mock
    private PayoutRepository payoutRepository;

    @Mock
    private PayoutPolicyFactory payoutPolicyFactory;

    @Mock
    private PayoutReportService payoutReportService;

    @Mock
    private PayoutPolicy payoutPolicy;

    @InjectMocks
    private PayoutService sut;

    @Test
    void shouldGetPayoutsForCurrentDriverWithoutDateRange() {
        // Arrange
        CourierId courierId = new CourierId(UUID.randomUUID());
        List<Payout> expectedPayouts = List.of(
                createPayout(courierId, BigDecimal.valueOf(25.50)),
                createPayout(courierId, BigDecimal.valueOf(30.00))
        );

        given(payoutRepository.findByCourierId(courierId)).willReturn(expectedPayouts);

        // Act
        List<Payout> result = sut.getPayoutsForCurrentDriver(courierId, null, null);

        // Assert
        assertThat(result).isEqualTo(expectedPayouts);
        verify(payoutRepository).findByCourierId(courierId);
        verify(payoutRepository, never()).findByCourierIdAndDateRange(any(), any(), any());
    }

    @Test
    void shouldGetPayoutsForCurrentDriverWithDateRange() {
        // Arrange
        CourierId courierId = new CourierId(UUID.randomUUID());
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();

        Instant expectedStart = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant expectedEnd = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        List<Payout> expectedPayouts = List.of(createPayout(courierId, BigDecimal.valueOf(25.50)));

        given(payoutRepository.findByCourierIdAndDateRange(courierId, expectedStart, expectedEnd))
                .willReturn(expectedPayouts);

        // Act
        List<Payout> result = sut.getPayoutsForCurrentDriver(courierId, startDate, endDate);

        // Assert
        assertThat(result).isEqualTo(expectedPayouts);
        verify(payoutRepository).findByCourierIdAndDateRange(courierId, expectedStart, expectedEnd);
    }

    @Test
    void shouldThrowExceptionWhenStartDateIsAfterEndDateForDriver() {
        // Arrange
        CourierId courierId = new CourierId(UUID.randomUUID());
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().minusDays(5);

        // Act & Assert
        assertThatThrownBy(() -> sut.getPayoutsForCurrentDriver(courierId, startDate, endDate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date must be before end date");

        verify(payoutRepository, never()).findByCourierIdAndDateRange(any(), any(), any());
    }

    @Test
    void shouldGetPayoutsForCurrentDriverWhenOnlyStartDateIsNull() {
        // Arrange
        CourierId courierId = new CourierId(UUID.randomUUID());
        List<Payout> expectedPayouts = List.of(createPayout(courierId, BigDecimal.valueOf(25.50)));

        given(payoutRepository.findByCourierId(courierId)).willReturn(expectedPayouts);

        // Act
        List<Payout> result = sut.getPayoutsForCurrentDriver(courierId, null, LocalDate.now());

        // Assert
        assertThat(result).isEqualTo(expectedPayouts);
        verify(payoutRepository).findByCourierId(courierId);
    }

    @Test
    void shouldGetPayoutsForCurrentDriverWhenOnlyEndDateIsNull() {
        // Arrange
        CourierId courierId = new CourierId(UUID.randomUUID());
        List<Payout> expectedPayouts = List.of(createPayout(courierId, BigDecimal.valueOf(25.50)));

        given(payoutRepository.findByCourierId(courierId)).willReturn(expectedPayouts);

        // Act
        List<Payout> result = sut.getPayoutsForCurrentDriver(courierId, LocalDate.now(), null);

        // Assert
        assertThat(result).isEqualTo(expectedPayouts);
        verify(payoutRepository).findByCourierId(courierId);
    }

    @Test
    void shouldGetPayoutsForDateRangeWithoutDates() {
        // Arrange
        List<Payout> expectedPayouts = List.of(
                createPayout(new CourierId(UUID.randomUUID()), BigDecimal.valueOf(25.50)),
                createPayout(new CourierId(UUID.randomUUID()), BigDecimal.valueOf(30.00))
        );

        given(payoutRepository.findAll()).willReturn(expectedPayouts);

        // Act
        List<Payout> result = sut.getPayoutsForDateRange(null, null);

        // Assert
        assertThat(result).isEqualTo(expectedPayouts);
        verify(payoutRepository).findAll();
        verify(payoutRepository, never()).findByDateRange(any(), any());
    }

    @Test
    void shouldGetPayoutsForDateRangeWithDates() {
        // Arrange
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();

        Instant expectedStart = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant expectedEnd = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        List<Payout> expectedPayouts = List.of(
                createPayout(new CourierId(UUID.randomUUID()), BigDecimal.valueOf(25.50))
        );

        given(payoutRepository.findByDateRange(expectedStart, expectedEnd))
                .willReturn(expectedPayouts);

        // Act
        List<Payout> result = sut.getPayoutsForDateRange(startDate, endDate);

        // Assert
        assertThat(result).isEqualTo(expectedPayouts);
        verify(payoutRepository).findByDateRange(expectedStart, expectedEnd);
    }

    @Test
    void shouldThrowExceptionWhenStartDateIsAfterEndDateForDateRange() {
        // Arrange
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().minusDays(5);

        // Act & Assert
        assertThatThrownBy(() -> sut.getPayoutsForDateRange(startDate, endDate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date must be before end date");

        verify(payoutRepository, never()).findByDateRange(any(), any());
    }

    @Test
    void shouldPayAssignmentCorrectly() {
        // Arrange
        Assignment assignment = mock(Assignment.class);

        AssignmentId assignmentId = new AssignmentId(UUID.randomUUID());
        CourierId courierId = new CourierId(UUID.randomUUID());

        // Mock methods on the assignment
        given(assignment.getId()).willReturn(assignmentId);
        given(assignment.getCourierId()).willReturn(courierId);

        Instant readyForPickUp = Instant.now().minusSeconds(3600);
        Instant deliveredAt = Instant.now();
        given(assignment.getReadyForPickUpAt()).willReturn(readyForPickUp);
        given(assignment.getDeliveredAt()).willReturn(deliveredAt);

        // Mock payout policy
        given(payoutPolicyFactory.getPolicy("standard")).willReturn(payoutPolicy);
        given(payoutPolicy.calculate(any())).willReturn(new Money(BigDecimal.valueOf(50)));

        // Act
        sut.pay(assignment);

        // Assert
        ArgumentCaptor<Payout> captor = ArgumentCaptor.forClass(Payout.class);
        verify(payoutRepository).save(captor.capture());

        Payout savedPayout = captor.getValue();
        assertThat(savedPayout.assignmentId()).isEqualTo(assignmentId);
        assertThat(savedPayout.courierId()).isEqualTo(courierId);
        assertThat(savedPayout.amount().amount()).isEqualByComparingTo(BigDecimal.valueOf(50));
    }

    @Test
    void shouldThrowExceptionIfReadyForPickUpAtIsNull() {
        // Arrange
        Assignment assignment = mock(Assignment.class);
        given(assignment.getReadyForPickUpAt()).willReturn(null);
        given(assignment.getDeliveredAt()).willReturn(Instant.now());

        given(payoutPolicyFactory.getPolicy("standard")).willReturn(payoutPolicy);

        // Act & Assert
        assertThatThrownBy(() -> sut.pay(assignment))
                .isInstanceOf(NullPointerException.class);
    }

    // Helper method to create test payouts
    private Payout createPayout(CourierId courierId, BigDecimal amount) {
        return new Payout(
                new AssignmentId(UUID.randomUUID()),
                courierId,
                new Money(amount)
        );
    }

    @Test
    void shouldGeneratePayoutReportForAllDrivers() {
        // Arrange
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();

        // Prepare payouts that the repository will return
        List<Payout> payouts = List.of(
                new Payout(new AssignmentId(UUID.randomUUID()), new CourierId(UUID.randomUUID()), new Money(BigDecimal.valueOf(100))),
                new Payout(new AssignmentId(UUID.randomUUID()), new CourierId(UUID.randomUUID()), new Money(BigDecimal.valueOf(150)))
        );

        // Mock repository to return these payouts when called for the date range
        when(payoutRepository.findByDateRange(any(Instant.class), any(Instant.class))).thenReturn(payouts);

        // Mock the payoutReportService to return a dummy byte array
        byte[] dummyReport = new byte[]{1, 2, 3};
        when(payoutReportService.generateReport(payouts, startDate, endDate)).thenReturn(dummyReport);

        // Act
        byte[] result = sut.generatePayoutReportForAllDrivers(startDate, endDate);

        // Assert
        verify(payoutReportService).generateReport(payouts, startDate, endDate);
        assertNotNull(result);          // checks the result is not null
        assertThat(result).isEqualTo(dummyReport);  // optional: ensure it's exactly what you expect
    }
}