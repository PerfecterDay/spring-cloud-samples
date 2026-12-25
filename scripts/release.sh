#!/usr/bin/env bash
#
# 发布助手:根据 Conventional Commits 计算下个版本号,更新 CHANGELOG 与 pom 版本,提交并打 tag。
#
# 用法:
#   ./scripts/release.sh            # 自动按 commit 计算版本(feat->minor, fix->patch, 破坏性->major)
#   ./scripts/release.sh 1.2.0      # 指定版本号
#
# 完成后自行检查,再执行: git push && git push --tags
#
set -euo pipefail
cd "$(dirname "$0")/.."

if ! command -v git-cliff >/dev/null 2>&1; then
  echo "错误:未安装 git-cliff(brew install git-cliff)" >&2
  exit 1
fi

# 1) 确定版本号。
if [[ $# -ge 1 ]]; then
  NEXT="${1#v}"
else
  NEXT="$(git-cliff --bumped-version | sed 's/^v//')"
fi
echo ">> 目标版本: $NEXT"

# 2) 用「已发布版本」重写 CHANGELOG(把 [unreleased] 变成 [$NEXT] - 日期)。
git-cliff --tag "v$NEXT" -o CHANGELOG.md

# 3) 同步 Maven 版本(父 pom 及继承它的子模块)。
mvn -q versions:set -DnewVersion="$NEXT" -DprocessAllModules=true -DgenerateBackupPoms=false

# 4) 提交并打 tag(chore(release) 在 cliff.toml 中已配置为不进入 changelog)。
git add CHANGELOG.md pom.xml order-svc/pom.xml order-gateway/pom.xml
git commit -m "chore(release): v$NEXT"
git tag -a "v$NEXT" -m "Release v$NEXT"

echo ">> 完成。检查无误后执行: git push && git push --tags"
