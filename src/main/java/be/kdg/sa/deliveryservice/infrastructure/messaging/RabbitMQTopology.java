package be.kdg.sa.deliveryservice.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String RESTAURANT_EXCHANGE_NAME = "restaurant.events";
    public static final String DELIVERY_EXCHANGE_NAME = "delivery.events";

    public static final String DELIVERY_RESTAURANT_ORDER_ACCEPTED_QUEUE = "delivery.restaurant.accepted";
    public static final String DELIVERY_RESTAURANT_ORDER_PREPARING_QUEUE = "delivery.restaurant.preparing";
    public static final String DELIVERY_RESTAURANT_ORDER_READY_FOR_PICKUP_QUEUE = "delivery.restaurant.ready-for-pickup";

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

    @Bean
    Queue deliveryRestaurantOrderPreparingQueue() {
        return QueueBuilder.nonDurable(DELIVERY_RESTAURANT_ORDER_PREPARING_QUEUE).build();
    }

    @Bean
    Queue deliveryRestaurantOrderReadyForPickupQueue() {
        return QueueBuilder.nonDurable(DELIVERY_RESTAURANT_ORDER_READY_FOR_PICKUP_QUEUE).build();
    }

    // Bindings

    @Bean
    Binding orderAcceptedBinding() {
        return BindingBuilder.bind(deliveryRestaurantOrderAcceptedQueue()).to(restaurantExchange()).with("order.accepted");
    }

    @Bean
    Binding orderPreparingBinding() {
        return BindingBuilder.bind(deliveryRestaurantOrderPreparingQueue()).to(restaurantExchange()).with("order.preparing");
    }

    @Bean
    Binding orderReadyForPickupBinding() {
        return BindingBuilder.bind(deliveryRestaurantOrderReadyForPickupQueue()).to(restaurantExchange()).with("order.ready-for-pickup");
    }

}
