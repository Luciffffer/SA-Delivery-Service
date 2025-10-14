package be.kdg.sa.deliveryservice.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String RESTAURANT_EXCHANGE_NAME = "restaurant.events";
    public static final String DELIVERY_EXCHANGE_NAME = "delivery.events";

    public static final String DELIVERY_RESTAURANT_ORDER_ACCEPTED_QUEUE = "delivery.restaurant.accepted";

    // Exchanges

    @Bean
    TopicExchange restaurantExchange() {
        return new TopicExchange(RESTAURANT_EXCHANGE_NAME);
    }

    @Bean
    TopicExchange deliveryExchange() {
        return new TopicExchange(DELIVERY_EXCHANGE_NAME);
    }

    // Queues

    @Bean
    Queue deliveryRestaurantOrderAcceptedQueue() {
        return QueueBuilder.nonDurable(DELIVERY_RESTAURANT_ORDER_ACCEPTED_QUEUE).build();
    }

    // Bindings

    @Bean
    Binding orderAcceptedBinding() {
        return BindingBuilder.bind(deliveryRestaurantOrderAcceptedQueue()).to(restaurantExchange()).with("order.accepted");
    }

}
