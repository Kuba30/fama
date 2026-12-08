package com.example.fama.kafka;

import com.example.fama.models.entities.AuthUser;
import com.example.fama.models.entities.Order;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Async
    public void publishOrderPlaced(Order order, AuthUser authUser) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("orderId", order.getId());
            event.put("userId", order.getUserId());
            event.put("userEmail", authUser.getEmail());
            event.put("userName", authUser.getName());
            event.put("status", order.getStatus());
            event.put("totalPrice", order.getTotalPrice());
            event.put("shippingAddress", order.getShippingAddress());

            String message = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(KafkaTopics.ORDER_PLACED, // ← constant
                            String.valueOf(order.getUserId()),     // ← key for partitioning
                            message)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("Published order.placed orderId={} partition={} offset={}",
                                    order.getId(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        } else {
                            log.error("Failed to publish order.placed orderId={}: {}",
                                    order.getId(), ex.getMessage());
                        }
                    });

        } catch (Exception e) {
            log.error("Failed to serialize order.placed: {}", e.getMessage());
        }
    }

    @Async
    public void publishOrderStatusUpdated(Order order, AuthUser authUser) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("orderId", order.getId());
            event.put("userId", order.getUserId());
            event.put("userEmail", authUser.getEmail());
            event.put("userName", authUser.getName());
            event.put("status", order.getStatus());
            event.put("totalPrice", order.getTotalPrice());
            event.put("shippingAddress", order.getShippingAddress());

            String message = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(KafkaTopics.ORDER_STATUS_UPDATED, // ← constant
                            String.valueOf(order.getUserId()),
                            message)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("Published order.status.updated orderId={} status={}",
                                    order.getId(), order.getStatus());
                        } else {
                            log.error("Failed to publish order.status.updated orderId={}: {}",
                                    order.getId(), ex.getMessage());
                        }
                    });

        } catch (Exception e) {
            log.error("Failed to serialize order.status.updated: {}", e.getMessage());
        }
    }
}