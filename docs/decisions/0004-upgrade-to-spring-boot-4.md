# 0004. 升级到 Spring Boot 4

- 状态: 已接受
- 日期: 2026-12-25
- 相关会话: docs/sessions/2026-12-25-spring-boot-4-upgrade.md

## 背景 (Context)

用户要求把项目从 Spring Boot 3.5 升级到 Spring Boot 4。Boot 4 基于 Spring Framework 7、
Jackson 3,并对代码库做了模块化拆分(更小、更聚焦的 jar)。

## 决策 (Decision)

- Spring Boot `3.5.6` → **`4.0.11`**(当前 4.0.x 最新补丁,支持 Java 17–25)。
- Spring Cloud `2025.0.0` → **`2025.1.6`**(Oakwood)。这是关键:**Spring Cloud 2025.0.x 与 Boot 4 不兼容**
  (`NoSuchMethodError`),2025.1.1 起才兼容 Boot 4.0.x,2025.1.2+ 同时支持 4.0.x/4.1.x。
- Web starter 更名:`spring-boot-starter-web` → **`spring-boot-starter-webmvc`**(两个模块)。
- 测试:Boot 4 模块化后,`@WebMvcTest` / `MockMvc` 自动配置移入
  **`spring-boot-starter-webmvc-test`** 模块(新包 `org.springframework.boot.webmvc.test.autoconfigure`)。
  `order-svc` 的测试依赖改为该 starter(它传递包含 `spring-boot-starter-test`),并更新 import。
- Java 保持 21(Boot 4 支持 17–25)。

## 备选方案 (Alternatives)

- 停留在 Boot 3.5 —— 用户明确要求升级,未选。
- 直接上 Boot 4.1.x / Spring Cloud 2026.0.x —— 更新但非必要;选 4.0.x 最新补丁更稳,且 2025.1.6 已兼容。

## 影响 (Consequences)

- 正面:`mvn verify` 4 个测试全绿;Docker 端到端验证 12 次请求 4/4/4 均匀分布,轮询在 Boot 4 下正常。
- 代价/注意:
  - Spring Cloud 必须 ≥ 2025.1.1,否则与 Boot 4 冲突。
  - Boot 4 用 Jackson 3;本项目无直接 Jackson API 调用,`Instant` 等序列化照常(ISO 字符串)。
  - 其他未用到的 slice(如 `@DataJpaTest`)在 Boot 4 也换了包,日后若引入需注意。
