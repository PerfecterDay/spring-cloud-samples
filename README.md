# spring-cloud-sample

A minimal Spring Boot / Spring Cloud sample with two modules:

- **`order-svc`** — an order service that registers itself with **Consul** service discovery.
- **`order-gateway`** — receives the customer's browser request and calls `order-svc`
  through Consul discovery using **Spring Cloud LoadBalancer** with an explicit
  **round-robin** strategy (`RoundRobinLoadBalancer`).

The sample ships with a Docker Compose file that runs Consul, **3 replicas of
`order-svc`**, and the gateway, so you can watch round-robin load balancing in action.

## Endpoints

| Service       | Endpoint                 | Description                                   |
|---------------|--------------------------|-----------------------------------------------|
| order-gateway | `GET /orders/{id}`       | Customer entry point; proxies to `order-svc`. |
| order-svc     | `GET /orders/{id}`       | Returns the order plus which instance served it (`servedBy`). |
| both          | `GET /actuator/health`   | Health probe used by Consul.                  |

A gateway response looks like:

```json
{
  "orderId": "1001",
  "status": "CONFIRMED",
  "servedBy": "33201754d328",
  "servedCount": 6,
  "servedAt": "2026-12-25T03:25:33.749Z"
}
```

`servedBy` is the hostname of the `order-svc` container that handled the call.
Repeat the request and watch it rotate across the three instances.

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
for i in $(seq 1 15); do curl -s http://localhost:18080/orders/1001; echo; done
```

You will see the `servedBy` value cycle evenly across the 3 `order-svc` instances
(e.g. 5 / 5 / 5 for 15 requests), confirming round-robin load balancing.

Useful extras:

- Consul UI: <http://localhost:8500>
- Registered instances: `curl http://localhost:8500/v1/health/service/order-svc?passing=true`

Scale the number of order-svc instances up or down:

```bash
docker compose up -d --scale order-svc=5
```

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
  binds the `order-svc` client to a `RoundRobinLoadBalancer`
  (`com.example.gateway.loadbalancer.RoundRobinConfig`).
- Instances are discovered from Consul; each `order-svc` container registers with a
  unique instance id derived from its hostname.
