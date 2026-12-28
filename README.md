# spring-cloud-sample

A minimal Spring Boot / Spring Cloud sample with two modules:

- **`order-svc`** — an order service that registers itself with **Consul** service discovery.
- **`order-gateway`** — receives the customer's browser request and calls `order-svc`
  through Consul discovery using **Spring Cloud LoadBalancer** with a **zone-preference +
  round-robin** strategy: it prefers `order-svc` instances in its own zone and round-robins
  among them, falling back to round-robin over all instances when its zone has none.

The sample ships with a Docker Compose file that runs Consul, **2 `order-svc` replicas in
`zone1` and 2 in `zone2`**, and a gateway that prefers `zone1`, so you can watch both the
zone preference and the round-robin within a zone.

## Endpoints

| Service       | Endpoint                 | Description                                   |
|---------------|--------------------------|-----------------------------------------------|
| order-gateway | `GET /orders/{id}`       | Customer entry point; proxies to `order-svc`. |
| order-svc     | `GET /orders/{id}`       | Returns the order plus which instance served it (`servedBy`) and its `zone`. |
| both          | `GET /actuator/health`   | Health probe used by Consul.                  |

A gateway response looks like:

```json
{
  "orderId": "1001",
  "status": "CONFIRMED",
  "servedBy": "b941f294f661",
  "zone": "zone1",
  "servedCount": 6,
  "servedAt": "2026-12-25T03:25:33.749Z"
}
```

`servedBy` is the hostname of the `order-svc` container that handled the call and `zone`
is that instance's zone. Repeat the request and watch it rotate across the preferred-zone
instances only.

## Build & test

Requires JDK 21 and Maven.

```bash
mvn verify
```

## Run everything in Docker (with load-balancing demo)

The images copy the pre-built jars, so build them first:

```bash
mvn -DskipTests package
docker compose up -d --build
```

Then, from your browser or curl, hit the gateway (mapped to host port **18080**):

```bash
# Browser: http://localhost:18080/orders/1001
for i in $(seq 1 16); do curl -s http://localhost:18080/orders/1001; echo; done
```

The gateway prefers `zone1`, so every request is served by a **zone1** instance, split
evenly between the two (e.g. 8 / 8 for 16 requests). The `zone2` instances receive no
traffic while `zone1` is healthy.

### Verify the fallback

Deregister the `zone1` instances and the gateway falls back to round-robin over `zone2`:

```bash
for id in $(curl -s http://localhost:8500/v1/health/service/order-svc \
  | python3 -c "import sys,json;[print(s['Service']['ID']) for s in json.load(sys.stdin) if s['Service']['Meta'].get('zone')=='zone1']"); do
  curl -s -X PUT http://localhost:8500/v1/agent/service/deregister/$id
done
sleep 12   # wait for the LB cache (ttl 5s) to refresh
for i in $(seq 1 12); do curl -s http://localhost:18080/orders/1001; echo; done
# now every response shows "zone": "zone2"
```

Useful extras:

- Consul UI: <http://localhost:8500>
- Registered instances: `curl http://localhost:8500/v1/health/service/order-svc?passing=true`

Change the gateway's preferred zone with the `LB_ZONE` env var, or an instance's zone with
`ZONE`, in `docker-compose.yml`.

Tear everything down:

```bash
docker compose down
```

> Note: the gateway is published on host port **18080** (not 8080) to avoid clashing
> with anything already using 8080 on your machine. Change the mapping in
> `docker-compose.yml` if you prefer a different port.

## How load balancing is wired

- `order-gateway` declares a `@LoadBalanced RestClient.Builder`
  (`RestClientConfig`). Calls use the logical service id as the host:
  `restClient.get().uri("http://order-svc/orders/{id}", id)`.
- `@LoadBalancerClient(name = "order-svc", configuration = RoundRobinConfig.class)`
  binds the `order-svc` client to a custom config
  (`com.example.gateway.loadbalancer.RoundRobinConfig`) that provides:
  - a `ServiceInstanceListSupplier` built with
    `.withBlockingDiscoveryClient().withCaching().withZonePreference()` — it filters
    instances to the gateway's zone (`spring.cloud.loadbalancer.zone`, default `zone1`),
    comparing it against each instance's `zone` metadata, and returns all instances when
    the zone is unset or empty; and
  - a `RoundRobinLoadBalancer` that round-robins over whatever the supplier returns.
- Each `order-svc` instance advertises its zone as Consul metadata
  (`spring.cloud.consul.discovery.metadata.zone`, default `zone1`); Consul discovery does
  not set the LoadBalancer zone automatically, so the gateway sets it explicitly.
- Instances are discovered from Consul; each `order-svc` container registers with a
  unique instance id derived from its hostname.
