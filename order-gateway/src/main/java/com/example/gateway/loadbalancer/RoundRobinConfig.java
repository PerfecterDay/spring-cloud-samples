package com.example.gateway.loadbalancer;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * Load balancing strategy for the {@code order-svc} client: zone preference plus round-robin.
 *
 * <p>The instance-list supplier filters instances to the gateway's own zone
 * (from {@code spring.cloud.loadbalancer.zone}, matched against each instance's {@code zone}
 * metadata); if that zone is unset or empty, it returns all instances. The
 * {@link RoundRobinLoadBalancer} then round-robins over whatever the supplier returns, so the
 * effective behaviour is round-robin <em>within the preferred zone</em>, falling back to
 * round-robin over all instances.
 *
 * <p>This class is intentionally NOT annotated with {@code @Configuration} so that it is not
 * picked up by the application's component scan. It is applied only to the {@code order-svc}
 * client via {@code @LoadBalancerClient} and therefore does not affect other clients.
 */
public class RoundRobinConfig {

    @Bean
    public ServiceInstanceListSupplier orderServiceInstanceListSupplier(
            ConfigurableApplicationContext context) {
        return ServiceInstanceListSupplier.builder()
                .withBlockingDiscoveryClient()
                .withCaching()
                .withZonePreference()
                .build(context);
    }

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
