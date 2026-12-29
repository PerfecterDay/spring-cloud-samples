package com.example.ordersvc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@TestPropertySource(properties = {
        "INSTANCE_ID=test-instance",
        "spring.cloud.consul.discovery.metadata.zone=zone1"
})
// The OrderController's served-count counter is a shared singleton; this test advances it,
// so reset the context afterwards to keep other @WebMvcTest classes isolated.
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class OrderServedCountTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void servedCountIncrementsByOnePerRequest() throws Exception {
        long first = servedCount("1");
        long second = servedCount("2");
        long third = servedCount("3");

        assertThat(second).isEqualTo(first + 1);
        assertThat(third).isEqualTo(second + 1);
    }

    private long servedCount(String orderId) throws Exception {
        MvcResult result = mockMvc.perform(get("/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andReturn();
        Number count = JsonPath.read(result.getResponse().getContentAsString(), "$.servedCount");
        return count.longValue();
    }
}
