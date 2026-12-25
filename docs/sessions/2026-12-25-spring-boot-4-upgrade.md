# 会话日志: 升级到 Spring Boot 4

- 日期: 2026-12-25
- 参与: 用户 + AI(Cosmos)
- 相关 ADR: 0004

## 需求 / 意图

用户:"使用 springboot 4"—— 把项目从 Boot 3.5 升级到 Boot 4。

## 关键决策(详见 ADR-0004)

- Boot 3.5.6 → 4.0.11;Spring Cloud 2025.0.0 → 2025.1.6(Boot 4 必须用 2025.1.x)。
- web starter → webmvc;测试加 `spring-boot-starter-webmvc-test` 并改 import。

## 过程 / 排查

1. 查官方兼容矩阵:确认 Boot 4 需 Spring Cloud 2025.1.x(2025.0.x 会 `NoSuchMethodError`),
   Maven Central 最新 Oakwood 补丁为 2025.1.6。
2. 改父 pom 版本 + 两个模块 web→webmvc,首次 `mvn verify`:编译通过,但 `OrderControllerTest`
   的 `MockMvc` 为 null。
3. 定位:Boot 4 模块化把 `@WebMvcTest`/`MockMvc` 自动配置移到 `spring-boot-starter-webmvc-test`。
   `order-svc` 测试依赖换成该 starter,import 改为 `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`。
4. 再次 `mvn verify`:4 测试全绿。

## 改动

- `pom.xml`:parent `4.0.11`,`spring-cloud.version=2025.1.6`。
- `order-svc/pom.xml`、`order-gateway/pom.xml`:`spring-boot-starter-web` → `spring-boot-starter-webmvc`。
- `order-svc/pom.xml`:测试 starter 换成 `spring-boot-starter-webmvc-test`。
- `order-svc/.../OrderControllerTest.java`:更新 `@WebMvcTest` import。
- `cliff.toml`:新增 `build` 提交分组。
- 文档:ADR-0004 + 本会话日志。

## 验证

- `mvn verify`:BUILD SUCCESS,4 测试全绿。
- Docker 端到端:3 个 `order-svc` 在 Consul 健康通过;网关 `GET /orders/2002` 请求 12 次,
  `servedBy` 在 3 实例上 **4/4/4** 均匀分布,确认 Boot 4 下轮询正常。随后 `docker compose down`。

## 遗留 / 后续

- 相关 commit: `9cbae8b`(build: Boot 4 升级)。
