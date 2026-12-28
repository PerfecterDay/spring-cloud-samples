package com.example.gateway.loadbalancer;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.config.LoadBalancerZoneConfig;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.core.ZonePreferenceServiceInstanceListSupplier;

import reactor.core.publisher.Flux;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the zone-preference behaviour that {@link RoundRobinConfig} wires via
 * {@code withZonePreference()}: the supplier returns only same-zone instances, and falls
 * back to all instances when the preferred zone has none.
 */
class ZonePreferenceSupplierTest {

    private static ServiceInstance instance(String id, String zone) {
        return new DefaultServiceInstance(id, "order-svc", "127.0.0.1", 8081, false,
                Map.of("zone", zone));
    }

    private static ZonePreferenceServiceInstanceListSupplier supplierFor(
            String preferredZone, List<ServiceInstance> instances) {
        ServiceInstanceListSupplier delegate = new ServiceInstanceListSupplier() {
            @Override
            public String getServiceId() {
                return "order-svc";
            }

            @Override
            public Flux<List<ServiceInstance>> get() {
                return Flux.just(instances);
            }
        };
        return new ZonePreferenceServiceInstanceListSupplier(delegate,
                new LoadBalancerZoneConfig(preferredZone));
    }

    @Test
    void prefersInstancesInTheConfiguredZone() {
        List<ServiceInstance> all = List.of(
                instance("svc-a", "zone1"),
                instance("svc-b", "zone1"),
                instance("svc-c", "zone2"));

        List<ServiceInstance> filtered = supplierFor("zone1", all).get().blockFirst();

        assertThat(filtered)
                .extracting(ServiceInstance::getInstanceId)
                .containsExactly("svc-a", "svc-b");
    }

    @Test
    void fallsBackToAllInstancesWhenPreferredZoneHasNone() {
        List<ServiceInstance> all = List.of(
                instance("svc-c", "zone2"),
                instance("svc-d", "zone3"));

        List<ServiceInstance> filtered = supplierFor("zone1", all).get().blockFirst();

        assertThat(filtered)
                .extracting(ServiceInstance::getInstanceId)
                .containsExactly("svc-c", "svc-d");
    }
}
