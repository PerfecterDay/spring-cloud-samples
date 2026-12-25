# 会话日志: 搭建 order-svc + order-gateway 并引入文档体系

- 日期: 2026-12-25
- 参与: 用户 + AI(Cosmos)
- 相关 commit: `ffb6dda`(feat: 应用代码), `4f5db89`(docs: 文档体系)
- 相关 ADR: 0001, 0002, 0003

## 需求 / 意图

1. 根据 `brief.md` 完成代码:两个 Spring Boot/Cloud 模块,`order-svc` 注册到 Consul;
   另一模块收到请求后调用 `order-svc`,支持 round-robin 负载均衡;能用 Docker 在本机起多个
   `order-svc` 实例验证负载均衡。验收:浏览器访问接口即可完成对 `order-svc` 的调用。
2. 追问:`INSTANCE_ID` / `HOSTNAME` 是不是 Spring Boot 默认会给值?
3. 需求:为这个 AI 从 0 搭建的项目建立文档与版本跟踪,保存每次对话、需求、功能记录。

## 关键决策

- Consul 做服务发现 —— ADR-0001
- 显式 RoundRobinLoadBalancer + 基于 HOSTNAME 的唯一 instance-id —— ADR-0002
- Docker 镜像复制预构建 jar —— ADR-0003
- 文档三层体系(需求 / 会话 / 决策)+ CHANGELOG + Conventional Commits —— 见 `docs/README.md`

## 改动

- 多模块工程:`pom.xml`(父,Boot 3.5.6 / Spring Cloud 2025.0.0 / Java 21)。
- `order-svc/`:`OrderSvcApplication`、`OrderController`(`GET /orders/{id}`,返回 `servedBy`)、
  `application.yml`、`Dockerfile`、`OrderControllerTest`。
- `order-gateway/`:`GatewayApplication`、`GatewayController`、`RestClientConfig`(`@LoadBalanced`)、
  `loadbalancer/RoundRobinConfig`、`application.yml`、`Dockerfile`、
  `RoundRobinConfigTest` + `GatewayApplicationTests`。
- `docker-compose.yml`(Consul + 3×order-svc + gateway)、`.dockerignore`、`README.md`。
- 文档体系:`docs/`、`CHANGELOG.md`、`.gitignore`。

### 关于问题 2 的结论

`INSTANCE_ID`、`HOSTNAME` 都不是 Spring Boot 属性,Boot 不提供默认值,只是从 `systemEnvironment`
读取:`INSTANCE_ID` 纯自定义、默认不存在;`HOSTNAME` 在 Docker 容器内被运行时设为容器 ID,
在 macOS 宿主 shell 里是 bash 变量但未 export,Spring 读不到。故用逐级兜底
`${INSTANCE_ID:${HOSTNAME:${server.port}}}`。

## 验证

- `mvn verify`:BUILD SUCCESS,4 个测试全绿。
- Docker 端到端:3 个 `order-svc` 在 Consul 健康通过;网关 `GET /orders/1001` 请求 15 次,
  `servedBy` 在 3 实例上 5/5/5 均匀分布,确认轮询生效。随后 `docker compose down`。

## 遗留 / 后续

- 生产环境建议把 LoadBalancer 缓存换成 Caffeine(当前为默认缓存,有 WARN 提示)。
- 若需本机(非 Docker)起多实例,记得为每个进程传不同 `SERVER_PORT`/`INSTANCE_ID`。
