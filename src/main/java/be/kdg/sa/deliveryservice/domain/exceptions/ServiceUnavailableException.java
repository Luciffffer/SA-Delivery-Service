package be.kdg.sa.deliveryservice.domain.exceptions;

public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String serviceName, Throwable cause) {
        super("Service " + serviceName + " is currently unavailable", cause);
    }
}
