package com.example.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.cloud.consul.enabled=false",
        "spring.cloud.service-registry.auto-registration.enabled=false"
})
class GatewayApplicationTests {

    @Test
    void contextLoads() {
    }
}
