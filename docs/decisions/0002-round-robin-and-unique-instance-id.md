# 0002. 轮询负载均衡 + 唯一 instance-id

- 状态: 已接受
- 日期: 2026-12-25
- 相关会话: docs/sessions/2026-12-25-initial-build.md

## 背景 (Context)

brief.md 要求使用 round-robin 策略,并能用 Docker 在本机起多个 `order-svc` 实例验证负载均衡。

## 决策 (Decision)

1. 网关用 `@LoadBalanced RestClient`,并通过
   `@LoadBalancerClient(name="order-svc", configuration=RoundRobinConfig.class)`
   显式绑定 `RoundRobinLoadBalancer`。
2. instance-id 配置为 `${spring.application.name}-${INSTANCE_ID:${HOSTNAME:${server.port}}}`。
   `INSTANCE_ID`、`HOSTNAME` 都不是 Spring Boot 默认属性:`HOSTNAME` 在 Docker 容器内由运行时注入(容器 ID),
   在 macOS 宿主 shell 里未 export;因此用「INSTANCE_ID → HOSTNAME → server.port」逐级兜底,
   保证 Docker 多副本下每个实例 id 唯一。

## 备选方案 (Alternatives)

- 依赖 Spring Cloud LoadBalancer 默认(本就是轮询)—— 可行,但显式声明更贴合需求、意图更清晰。
- 用随机值做 instance-id —— 可唯一但不可读;用 HOSTNAME 既唯一又能在响应 `servedBy` 里直观看出是哪个实例。

## 影响 (Consequences)

- 正面:15 次请求在 3 实例上 5/5/5 均匀分布,验证通过。
- 注意:本机非 Docker 跑多实例时,需手动为每个进程传不同的 `SERVER_PORT`(和/或 `INSTANCE_ID`)。
