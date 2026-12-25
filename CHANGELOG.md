# Changelog

本项目所有值得注意的变更都记录在此文件中。

格式遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/),
版本号遵循 [语义化版本 SemVer](https://semver.org/lang/zh-CN/)。

## [Unreleased]

### Added
- `order-svc` 模块:订单服务,注册到 Consul,提供 `GET /orders/{id}`,响应中带 `servedBy`(处理该请求的实例)。
- `order-gateway` 模块:客户入口,`GET /orders/{id}` 经 Consul 发现 + Spring Cloud LoadBalancer **轮询(round-robin)** 调用 `order-svc`。
- `docker-compose.yml`:一键启动 Consul + 3 个 `order-svc` 副本 + 网关,用于演示本机多实例负载均衡。
- 文档体系:`docs/`(约定、ADR、会话日志)、`CHANGELOG.md`、`.gitignore`。

### Notes
- 本机已验证:网关 15 次请求在 3 个实例上 5/5/5 均匀分布,确认轮询生效。
- 网关宿主端口映射为 **18080**(避开本机已占用的 8080)。

[Unreleased]: https://example.com/your-repo/compare/HEAD
