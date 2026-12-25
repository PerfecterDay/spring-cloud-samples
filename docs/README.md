# 项目文档与版本跟踪约定

本项目由 AI 辅助从 0 开始构建。为了能回溯「**需求 → 对话 → 决策 → 代码**」的完整链路,
我们用 Git 跟踪代码,用本目录下的 Markdown 跟踪过程。

## 目录结构

```
.
├── brief.md                  # 最初的需求 brief(项目起点,保持原样)
├── CHANGELOG.md              # 由 git-cliff 自动生成的功能变更历史(勿手改)
├── cliff.toml                # git-cliff 配置(分组、版本 bump 规则)
├── scripts/release.sh        # 一键发布:算版本 + 更 CHANGELOG + 同步 pom + 打 tag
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
5. `git-cliff -o CHANGELOG.md` 重新生成变更日志(从 commit 自动汇总)。

## CHANGELOG 自动化(git-cliff)

`CHANGELOG.md` 由 [git-cliff](https://git-cliff.org) 根据 Conventional Commits 自动生成,
配置在 `cliff.toml`。**不要手改 `CHANGELOG.md`**——改 commit message / 重跑命令即可。

安装:`brew install git-cliff`。常用命令:

```bash
git-cliff -o CHANGELOG.md     # 用当前全部提交生成(未发布部分归在 [unreleased])
git-cliff --bumped-version    # 打印根据提交算出的下个版本号
git-cliff --unreleased        # 只看自上个 tag 以来的未发布变更
```

版本号规则(`cliff.toml` 的 `[bump]`):`feat`→minor、`fix`→patch、破坏性变更→major;
`docs/chore/ci/style/test/build/refactor/perf` 不触发版本变更。首个版本 `initial_tag = 1.0.0`。

### 发布一个版本

用脚本一键完成(算版本号 + 重写 CHANGELOG + 同步 `pom.xml` 版本 + 提交 + 打 tag):

```bash
./scripts/release.sh          # 自动版本号
./scripts/release.sh 1.2.0    # 或指定版本号
git push && git push --tags   # 检查无误后推送
```

> 注:git-cliff 自身不修改 `pom.xml`,所以 `release.sh` 额外调用 `mvn versions:set` 同步版本。

## 其他可选自动化

- **commitizen / cz-git**:交互式生成规范 commit。
- **commitlint + husky**:提交时校验 commit message 格式。
- **release-please**(上 GitHub 后):全自动发布 PR + GitHub Release,可替代 `release.sh`。
