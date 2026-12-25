package com.example.ordersvc;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

    private final String instanceId;
    private final AtomicLong counter = new AtomicLong();

    public OrderController(@Value("${INSTANCE_ID:${HOSTNAME:${server.port}}}") String instanceId) {
        this.instanceId = instanceId;
    }

    @GetMapping("/orders/{id}")
    public OrderResponse getOrder(@PathVariable String id) {
        return new OrderResponse(
                id,
                "CONFIRMED",
                instanceId,
                counter.incrementAndGet(),
                Instant.now());
    }

    public record OrderResponse(
            String orderId,
            String status,
            String servedBy,
            long servedCount,
            Instant servedAt) {
    }
}
