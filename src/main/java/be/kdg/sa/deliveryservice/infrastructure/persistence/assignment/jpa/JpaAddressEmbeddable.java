package be.kdg.sa.deliveryservice.infrastructure.persistence.assignment.jpa;

import be.kdg.sa.deliveryservice.domain.Address;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class JpaAddressEmbeddable {

    private String street;
    private String number;
    private String city;
    private String postalCode;
    private String country;

    protected JpaAddressEmbeddable() {} // For JPA

    public JpaAddressEmbeddable(
            String street,
            String number,
            String city,
            String postalCode,
            String country
    ) {
        this.street = street;
        this.number = number;
        this.city = city;
        this.postalCode = postalCode;
        this.country = country;
    }

    public Address toDomain() {
        return new Address(
                this.street,
                this.number,
                this.city,
                this.postalCode,
                this.country
        );
    }

    public static JpaAddressEmbeddable fromDomain(Address address) {
        return new JpaAddressEmbeddable(
                address.street(),
                address.number(),
                address.city(),
                address.postalCode(),
                address.country()
        );
    }

}
