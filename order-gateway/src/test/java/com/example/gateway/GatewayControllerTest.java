package com.example.gateway;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test for {@link GatewayController}: verifies it forwards the request to the
 * logical {@code order-svc} host via the load-balanced {@link RestClient} and returns
 * the downstream response body unchanged.
 */
class GatewayControllerTest {

    @Test
    void forwardsToOrderServiceAndReturnsBody() {
        RestClient restClient = mock(RestClient.class);
        RestClient.RequestHeadersUriSpec uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);
        Object expectedBody = Map.of("orderId", "42", "status", "CONFIRMED");

        when(restClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri("http://order-svc/orders/{id}", "42")).thenReturn(uriSpec);
        when(uriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(Object.class)).thenReturn(expectedBody);

        GatewayController controller = new GatewayController(restClient);
        Object result = controller.getOrder("42");

        assertThat(result).isSameAs(expectedBody);
        verify(uriSpec).uri(eq("http://order-svc/orders/{id}"), eq("42"));
    }
}
