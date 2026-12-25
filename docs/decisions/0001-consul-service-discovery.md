# 0001. 使用 Consul 做服务注册与发现

- 状态: 已接受
- 日期: 2026-12-25
- 相关会话: docs/sessions/2026-12-25-initial-build.md

## 背景 (Context)

brief.md 明确要求:`order-svc` 注册到 Consul,另一模块通过服务发现调用它,并支持负载均衡。

## 决策 (Decision)

两个模块都引入 `spring-cloud-starter-consul-discovery`,通过 Actuator 的
`/actuator/health` 作为 Consul 健康检查端点;Consul 地址通过
`CONSUL_HOST` / `CONSUL_PORT` 环境变量注入,默认 `localhost:8500`。

## 备选方案 (Alternatives)

- Eureka —— brief 指定了 Consul,未选。
- Nacos —— 非 brief 要求,未选。

## 影响 (Consequences)

- 正面:符合需求;Consul 自带 UI,便于观察实例注册情况。
- 代价:运行时多一个 Consul 依赖;本地/Docker 都需先启动 Consul。
- 注意:同端口多副本时 instance-id 必须唯一,见 ADR-0002。
