# 项目文档与版本跟踪约定

本项目由 AI 辅助从 0 开始构建。为了能回溯「**需求 → 对话 → 决策 → 代码**」的完整链路,
我们用 Git 跟踪代码,用本目录下的 Markdown 跟踪过程。

## 目录结构

```
.
├── brief.md                  # 最初的需求 brief(项目起点,保持原样)
├── CHANGELOG.md              # 面向用户的功能变更历史(不在 docs/ 下,放根目录更显眼)
└── docs/
    ├── README.md             # 本文件:约定说明
    ├── decisions/            # ADR:架构/技术决策记录(为什么这么做)
    │   ├── 0001-*.md
    │   └── template.md
    └── sessions/             # AI 会话日志(每次对话做了什么)
        ├── 2026-12-25-initial-build.md
        └── template.md
```

## 四类记录

1. **需求** —— `brief.md` 是起点;后续每轮对话衍生的新需求写进当次 `sessions/` 日志的「需求/意图」一节。
2. **对话** —— 每次与 AI 的会话新建一个 `docs/sessions/YYYY-MM-DD-<slug>.md`,照 `template.md` 填写。
3. **决策** —— 任何有取舍的技术选择(选型、版本、端口、权衡)写一个 ADR,照 `docs/decisions/template.md`。
4. **功能历史** —— 用户可见的变更记入 `CHANGELOG.md`(Keep a Changelog 格式)。

## Git 工作流约定

- **Conventional Commits**:`feat:` / `fix:` / `docs:` / `refactor:` / `chore:` / `test:` / `build:`。
  - 示例:`feat(gateway): round-robin load balancing over consul`
- **关联可追溯**:commit 正文引用 session/ADR 编号,session 日志里回填 commit hash。
- **标注 AI 协作**:commit 末尾加 trailer
  ```
  Co-authored-by: Cosmos <noreply@augmentcode.com>
  ```
- **版本号 SemVer**:发布时打 tag,如 `v0.1.0`;同步更新 `CHANGELOG.md` 与 `pom.xml` 的 `<version>`。
- **分支**:较大功能开 `feat/<name>` 分支,合并前跑 `mvn verify`。

## 一次典型循环

1. 和 AI 对话提出需求 → 新建 `docs/sessions/<date>-<slug>.md` 记录意图。
2. AI 改代码 → `mvn verify` 验证。
3. 有取舍的决定 → 补一个 `docs/decisions/NNNN-*.md`。
4. `git commit`(Conventional Commits + Co-authored-by)→ 把 hash 回填进 session 日志。
5. 用户可见变更 → 更新 `CHANGELOG.md`。

## 可选自动化(按需引入,默认手动即可)

- **commitizen / cz-git**:交互式生成规范 commit。
- **git-cliff** 或 **release-please / standard-version**:从 Conventional Commits 自动生成 `CHANGELOG.md` 和版本号。
- **commitlint + husky**:提交时校验 commit message 格式。
