# 会话日志: 改为 zone-preference 负载均衡

- 日期: 2026-12-28
- 参与: 用户 + AI(Cosmos)
- 相关 ADR: 0005

## 需求 / 意图

用户:"使用 zone prefer 的负载均衡策略"—— 网关优先调用同 zone 的 `order-svc` 实例,
在同 zone 无实例时回退。

## 关键决策(详见 ADR-0005)

- 在 `order-svc` 客户端叠加 `withZonePreference()` 的实例供应器 + 原 `RoundRobinLoadBalancer`:
  同 zone 内轮询,回退为全体轮询。
- 网关 zone 用 `spring.cloud.loadbalancer.zone`(Consul 不自动设),实例 zone 用 Consul 元数据。

## 过程 / 排查

1. 查官方文档确认:`ZonePreferenceServiceInstanceListSupplier` 读实例 `zone` 元数据过滤,
   Consul 需显式设 `spring.cloud.loadbalancer.zone`。
2. 改 `RoundRobinConfig` 增加供应器 bean;首次 Docker 跑出 500 ——
   `NoSuchBeanDefinitionException: ReactiveDiscoveryClient`(阻塞式应用无响应式 client)。
   改 `.withDiscoveryClient()` → `.withBlockingDiscoveryClient()`,修复。
3. compose 由"单服务 3 副本"改为"zone1 两副本 + zone2 两副本",网关 `LB_ZONE=zone1`。

## 改动

- `order-gateway/.../loadbalancer/RoundRobinConfig.java`:新增 zone-preference 供应器 bean
  (`withBlockingDiscoveryClient().withCaching().withZonePreference()`)。
- `order-gateway/.../application.yml`:`spring.cloud.loadbalancer.zone=${LB_ZONE:zone1}`。
- `order-svc/.../application.yml`:`discovery.metadata.zone=${ZONE:zone1}`。
- `order-svc/.../OrderController.java`:响应新增 `zone` 字段。
- `docker-compose.yml`:拆成 `order-svc-zone1`/`order-svc-zone2`,各 2 副本;网关 `LB_ZONE=zone1`。
- 测试:`ZonePreferenceSupplierTest`(过滤 + 回退);更新 `OrderControllerTest` 断言 `zone`。
- 文档:README、ADR-0005、本会话日志。

## 验证

- `mvn verify`:BUILD SUCCESS,5 个测试全绿(含 zone 过滤与回退)。
- Docker 端到端:4 实例(zone1×2 / zone2×2)注册。网关(zone1)16 次请求 **全部 zone1,8/8**;
  注销 zone1 后 12 次请求 **全部回退 zone2,6/6**。随后 `docker compose down`。

## 遗留 / 后续

- 相关 commit: `119b087`(feat: zone-preference)。
- Consul `-dev` 代理演示中偶发退出(环境,非代码)。
