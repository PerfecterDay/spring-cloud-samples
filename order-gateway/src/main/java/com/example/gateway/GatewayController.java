package com.example.gateway;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class GatewayController {

    private final RestClient orderServiceRestClient;

    public GatewayController(RestClient orderServiceRestClient) {
        this.orderServiceRestClient = orderServiceRestClient;
    }

    @GetMapping("/orders/{id}")
    public Object getOrder(@PathVariable String id) {
        return orderServiceRestClient.get()
                .uri("http://order-svc/orders/{id}", id)
                .retrieve()
                .body(Object.class);
    }
}
