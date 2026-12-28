# Changelog

本项目所有值得注意的变更都记录在此文件中。由 [git-cliff](https://git-cliff.org) 基于 [Conventional Commits](https://www.conventionalcommits.org) 自动生成,版本号遵循 [语义化版本 SemVer](https://semver.org/lang/zh-CN/)。

## [unreleased]

### 🚀 Features

- Order-svc + order-gateway with consul discovery and round-robin LB
- *(gateway)* Zone-preference load balancing over round-robin

### 📚 Documentation

- Add documentation and version-tracking system
- *(session)* Backfill commit hashes into 2026-12-25 session log
- Regenerate changelog and backfill Boot 4 session hash

### ⚙️ Miscellaneous Tasks

- Integrate git-cliff for automated changelog
- Track project skills and refresh changelog

### 🔧 Build & Dependencies

- Upgrade to Spring Boot 4.0 and Spring Cloud 2025.1
