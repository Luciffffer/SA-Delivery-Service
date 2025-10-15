package be.kdg.sa.deliveryservice.application;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SecurityService {

    public String getUsername() {
        Jwt jwt = getJwt();
        return jwt.getClaimAsString("preferred_username");
    }

    public UUID getUserId() {
        Jwt jwt = getJwt();
        return UUID.fromString(jwt.getClaimAsString("sub"));
    }

    private Jwt getJwt() {
        return (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
