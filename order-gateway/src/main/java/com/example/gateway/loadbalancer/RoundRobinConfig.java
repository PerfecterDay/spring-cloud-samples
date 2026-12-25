package com.example.gateway.loadbalancer;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * Explicit round-robin load balancing strategy for the {@code order-svc} client.
 *
 * <p>This class is intentionally NOT annotated with {@code @Configuration} so that it is not
 * picked up by the application's component scan. It is applied only to the {@code order-svc}
 * client via {@code @LoadBalancerClient} and therefore does not affect other clients.
 */
public class RoundRobinConfig {

    @Bean
    public ReactorLoadBalancer<ServiceInstance> orderServiceLoadBalancer(
            Environment environment,
            LoadBalancerClientFactory loadBalancerClientFactory) {
        String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
        return new RoundRobinLoadBalancer(
                loadBalancerClientFactory.getLazyProvider(name, ServiceInstanceListSupplier.class),
                name);
    }
}
