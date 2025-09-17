package com.mlorenzo.microservices.order.service;

import com.mlorenzo.microservices.order.client.InventoryClient;
import com.mlorenzo.microservices.order.dto.OrderRequest;
import com.mlorenzo.microservices.order.event.OrderPlacedEvent;
import com.mlorenzo.microservices.order.model.Order;
import com.mlorenzo.microservices.order.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;
    private final String topicName;

    public OrderServiceImpl(OrderRepository orderRepository, InventoryClient inventoryClient,
                            KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate,
                            @Value("${spring.kafka.template.default-topic}") String topicName) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    @Override
    public String placeOrder(OrderRequest orderRequest) {
        // Comunicación con el microservicio inventory-service
        boolean isProductInStock = inventoryClient.isInStock(orderRequest.skuCode(), orderRequest.quantity());

        if(isProductInStock) {
            Order savedOrder = orderRepository.save(toOrder(orderRequest));

            // Send message to Kafka Topic (orderNumber, email)
            OrderPlacedEvent orderPlacedEvent = new OrderPlacedEvent(savedOrder.getOrderNumber(),
                    orderRequest.userDetails().email(), orderRequest.userDetails().firstName(),
                    orderRequest.userDetails().lastName());

            log.info("Start sending OrderPlaceEvent {} to Kafka Topic {}", orderPlacedEvent, topicName);
            kafkaTemplate.send(topicName, orderPlacedEvent);
            log.info("End sending OrderPlaceEvent {} to Kafka Topic {}", orderPlacedEvent, topicName);

            return savedOrder.getOrderNumber();
        }

        throw new RuntimeException("Product with SkuCode " + orderRequest.skuCode() + " is not in stock");
    }

    private Order toOrder(OrderRequest orderRequest) {
        return Order.builder()
                .orderNumber(UUID.randomUUID().toString())
                .skuCode(orderRequest.skuCode())
                .price(orderRequest.price())
                .quantity(orderRequest.quantity())
                .build();
    }
}
