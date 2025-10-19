package be.kdg.sa.deliveryservice.domain;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.LocalDateTime;
import java.util.UUID;

// Yes this needs a secondary constructor for deserialization

public abstract class DomainEvent {
    private final UUID eventId;
    private final String eventType;
    private final LocalDateTime occurredOn;

    protected DomainEvent() {
        this.eventId = UUID.randomUUID();
        this.eventType = getEventTypeFromClass();
        this.occurredOn = LocalDateTime.now();
    }

    private String getEventTypeFromClass() {
        try {
            Field eventTypeField = getClass().getDeclaredField("EVENT_TYPE");
            if (!Modifier.isStatic(eventTypeField.getModifiers()) ||
                    !Modifier.isFinal(eventTypeField.getModifiers()) ||
                    !eventTypeField.getType().equals(String.class)) {
                throw new IllegalStateException(getClass().getSimpleName() +
                        " must have a public static final String field named EVENT_TYPE");
            }
            eventTypeField.setAccessible(true);
            return (String) eventTypeField.get(null);
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(getClass().getSimpleName() +
                    " must define: public static final String EVENT_TYPE", e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Unable to access EVENT_TYPE field in " +
                    getClass().getSimpleName(), e);
        }
    }

    public UUID getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public LocalDateTime getOccurredOn() {
        return occurredOn;
    }
}
