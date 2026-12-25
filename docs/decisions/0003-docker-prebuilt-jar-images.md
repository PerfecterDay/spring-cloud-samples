# 0003. Docker 镜像复制预构建 jar(而非镜像内构建)

- 状态: 已接受
- 日期: 2026-12-25
- 相关会话: docs/sessions/2026-12-25-initial-build.md

## 背景 (Context)

最初用多阶段 Dockerfile 在镜像内跑 Maven 构建,但两个镜像各自下载全部依赖,
耗时过长(单次构建 > 15 分钟超时)。

## 决策 (Decision)

改为:先在本机 `mvn -DskipTests package` 生成 jar,Dockerfile 用
`eclipse-temurin:21-jre` 基础镜像直接 `COPY` 对应模块的 jar。
构建上下文设为仓库根目录。`README.md` 与 Dockerfile 注释说明「需先 package」。

## 备选方案 (Alternatives)

- 多阶段镜像内构建 + BuildKit 缓存挂载(`--mount=type=cache,target=/root/.m2`)
  —— 更自包含,但首次仍慢;本地已有 `.m2` 缓存时复制 jar 最快最稳。

## 影响 (Consequences)

- 正面:镜像构建秒级完成,演示体验好。
- 代价:`docker compose up --build` 前必须先 `mvn -DskipTests package`。
- 注意:`.dockerignore` 不能排除 `target/`,否则拷不到 jar。
