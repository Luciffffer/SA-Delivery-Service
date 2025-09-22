package be.kdg.sa.deliveryservice.domain;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record Address(
        String street,
        String number,
        String postalCode,
        String municipality,
        String country
) { }
