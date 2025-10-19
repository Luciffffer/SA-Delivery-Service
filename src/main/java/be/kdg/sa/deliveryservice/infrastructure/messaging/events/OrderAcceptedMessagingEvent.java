package be.kdg.sa.deliveryservice.infrastructure.messaging.events;

import be.kdg.sa.deliveryservice.domain.DomainEvent;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public class OrderAcceptedMessagingEvent extends DomainEvent {
    public final static String EVENT_TYPE = "OrderAccepted";
    private final UUID orderId;
    private final UUID restaurantId;
    private final String restaurantName;
    private final String restaurantStreet;
    private final String restaurantNumber;
    private final String restaurantCity;
    private final String restaurantPostalCode;
    private final String restaurantCountry;

    @JsonCreator
    public OrderAcceptedMessagingEvent(
            @JsonProperty("orderId") String orderId,
            @JsonProperty("restaurantId") String restaurantId,
            @JsonProperty("restaurantName") String restaurantName,
            @JsonProperty("restaurantStreet") String restaurantStreet,
            @JsonProperty("restaurantNumber") String restaurantNumber,
            @JsonProperty("restaurantCity") String restaurantCity,
            @JsonProperty("restaurantPostalCode") String restaurantPostalCode,
            @JsonProperty("restaurantCountry") String restaurantCountry
    ) {
        super();
        this.orderId = UUID.fromString(orderId);
        this.restaurantId = UUID.fromString(restaurantId);
        this.restaurantName = restaurantName;
        this.restaurantStreet = restaurantStreet;
        this.restaurantNumber = restaurantNumber;
        this.restaurantCity = restaurantCity;
        this.restaurantPostalCode = restaurantPostalCode;
        this.restaurantCountry = restaurantCountry;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getRestaurantId() {
        return restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public String getRestaurantStreet() {
        return restaurantStreet;
    }

    public String getRestaurantNumber() {
        return restaurantNumber;
    }

    public String getRestaurantCity() {
        return restaurantCity;
    }

    public String getRestaurantPostalCode() {
        return restaurantPostalCode;
    }

    public String getRestaurantCountry() {
        return restaurantCountry;
    }
}