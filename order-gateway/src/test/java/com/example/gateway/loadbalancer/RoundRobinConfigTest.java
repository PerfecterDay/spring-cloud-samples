package com.example.gateway.loadbalancer;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.core.env.Environment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RoundRobinConfigTest {

    @Test
    void buildsRoundRobinLoadBalancerForOrderService() {
        Environment environment = mock(Environment.class);
        when(environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME)).thenReturn("order-svc");
        LoadBalancerClientFactory factory = mock(LoadBalancerClientFactory.class);

        ReactorLoadBalancer<ServiceInstance> loadBalancer =
                new RoundRobinConfig().orderServiceLoadBalancer(environment, factory);

        assertThat(loadBalancer).isInstanceOf(RoundRobinLoadBalancer.class);
    }
}
