package be.kdg.sa.deliveryservice.infrastructure.messaging;

import be.kdg.sa.deliveryservice.domain.DomainEvent;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConversionException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

// Sorry Lars, I know I'm building my own framework here,
// but I had to solve the RabbitMQ message conversion issue somehow...
// Conversion via __TypeId__ was not working as expected with multiple events
// in the same queue.

@Component
public class EventTypeBasedMessageConverter extends Jackson2JsonMessageConverter {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, Class<?>> eventTypeRegistry = new HashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(EventTypeBasedMessageConverter.class);

    public EventTypeBasedMessageConverter() {
        super();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        registerEventTypes();
    }

    private void registerEventTypes() {
        logger.info("Registering EventTypeBasedMessageConverter");

        ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AssignableTypeFilter(DomainEvent.class));

        for (BeanDefinition bd : scanner.findCandidateComponents("be.kdg.sa.deliveryservice.infrastructure.messaging.events")) {
            try {
                Class<?> clazz = Class.forName(bd.getBeanClassName());

                // Only register non-abstract classes
                if (!Modifier.isAbstract(clazz.getModifiers())){
                    // Try to get the EVENT_TYPE static field
                    try {
                        Field eventTypeField = clazz.getDeclaredField("EVENT_TYPE");
                        eventTypeField.setAccessible(true);
                        String eventType = (String) eventTypeField.get(null);
                        eventTypeRegistry.put(eventType, clazz);
                        logger.info("Registered event type: {} for class: {}", eventType, clazz.getSimpleName());
                    } catch (NoSuchFieldException | IllegalAccessException e1) {
                        // Unable to register this class
                        // Skip it
                    }
                }
            } catch (Exception e) {
                // Unable to register this class
                // Skip it
            }
        }
    }

    public void registerEventType(String eventType, Class<?> eventClass) {
        eventTypeRegistry.put(eventType, eventClass);
    }

    @Override
    public Object fromMessage(Message message) throws MessageConversionException {
        try {
            String json = new String(message.getBody(), StandardCharsets.UTF_8);
            JsonNode rootNode = objectMapper.readTree(json);
            JsonNode eventTypeNode = rootNode.path("eventType");

            if (eventTypeNode.isMissingNode()) {
                throw new MessageConversionException("Missing eventType field in message");
            }

            String eventType = eventTypeNode.asText();
            Class<?> targetClass = eventTypeRegistry.get(eventType);

            if (targetClass == null) {
                throw new MessageConversionException("Unregistered eventType: " + eventType);
            }

            logger.info("Converting message to event type: {} using class: {}", eventType, targetClass.getSimpleName());
            return objectMapper.readValue(json, targetClass);
        } catch (Exception e) {
            throw new MessageConversionException("Failed to convert message", e);
        }
    }
}
