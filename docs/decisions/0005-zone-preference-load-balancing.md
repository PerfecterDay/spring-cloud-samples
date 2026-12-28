# 0005. Zone-preference 负载均衡(叠加 round-robin)

- 状态: 已接受
- 日期: 2026-12-28
- 相关会话: docs/sessions/2026-12-28-zone-preference-lb.md

## 背景 (Context)

用户要求使用 zone-preference 的负载均衡策略:网关优先调用与自己同一 zone 的 `order-svc` 实例。

## 决策 (Decision)

在 `order-svc` 客户端配置(`RoundRobinConfig`)里,用
`ServiceInstanceListSupplier.builder().withBlockingDiscoveryClient().withCaching().withZonePreference().build(context)`
提供实例列表供应器,再保留原有的 `RoundRobinLoadBalancer`。两者叠加:

- `ZonePreferenceServiceInstanceListSupplier` 按实例的 `zone` 元数据过滤,只留下与网关 zone 相同的实例;
  若网关 zone 未设置或该 zone 无实例,则返回全部实例(自动回退)。
- `RoundRobinLoadBalancer` 在供应器返回的实例上轮询。
- 效果 = **同 zone 内轮询**,无同 zone 实例时回退为**全体轮询**。

配置来源:

- 网关 zone:`spring.cloud.loadbalancer.zone`(默认 `zone1`,env `LB_ZONE`)。Consul 发现**不会**自动设置
  LoadBalancer zone(仅 Eureka 会),所以必须显式配置。
- 实例 zone:`spring.cloud.consul.discovery.metadata.zone`(默认 `zone1`,env `ZONE`),作为 Consul 元数据广播;
  供应器读取实例元数据里的 `zone` 键。
- `order-svc` 响应新增 `zone` 字段,便于直观验证。

## 备选方案 (Alternatives)

- 用 `spring.cloud.loadbalancer.configurations=zone-preference` 全局预设 —— 更省代码,但会影响所有客户端;
  本项目用 `@LoadBalancerClient` 只作用于 `order-svc`,语义更局部、更贴合需求。
- `.withDiscoveryClient()`(响应式)—— 本项目是阻塞式 MVC,无 `ReactiveDiscoveryClient` bean,
  启动即 `NoSuchBeanDefinitionException`;必须用 `.withBlockingDiscoveryClient()`。

## 影响 (Consequences)

- 正面:Docker 两 zone 实测——网关(zone1)16 次请求全部命中 zone1 两实例(8/8);
  注销 zone1 后 12 次请求回退到 zone2(6/6)。单元测试覆盖过滤与回退两条路径。
- 注意:Consul `-dev` 代理偶发整体退出(环境问题,与代码无关);演示时如实例掉线以 Consul 实际状态为准。
