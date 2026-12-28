package com.example.ordersvc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@TestPropertySource(properties = {
        "INSTANCE_ID=test-instance",
        "spring.cloud.consul.discovery.metadata.zone=zone1"
})
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsOrderServedByInstance() throws Exception {
        mockMvc.perform(get("/orders/42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value("42"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.servedBy").value("test-instance"))
                .andExpect(jsonPath("$.zone").value("zone1"))
                .andExpect(jsonPath("$.servedCount").value(1));
    }
}
