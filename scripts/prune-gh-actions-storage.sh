#!/usr/bin/env bash
# 清理 GitHub Actions 历史缓存与多余构建产物，适配 GitHub Free 额度（10 GB 缓存 / 500 MB 产物）。
#
# 用法：
#   bash scripts/prune-gh-actions-storage.sh [--dry-run]
#
# 可选环境变量：
#   GITHUB_REPOSITORY         默认 echeao/hydroread
#   GH_TOKEN                  GitHub API Token（Actions 内传入 github.token）
#   KEEP_CACHES_PER_PREFIX    每类缓存前缀保留最新份数（默认 1）
#   KEEP_APK_ARTIFACTS        hydroread-apk-* 产物保留最新份数（默认 2）
#   KEEP_VERIFY_ARTIFACTS     verify-*-reports 产物保留最新份数（默认 3）
set -euo pipefail

DRY_RUN=0
if [ "${1:-}" = "--dry-run" ]; then
  DRY_RUN=1
elif [ -n "${1:-}" ]; then
  echo "Unknown argument: $1" >&2
  echo "Usage: $0 [--dry-run]" >&2
  exit 2
fi

REPO="${GITHUB_REPOSITORY:-echeao/hydroread}"
KEEP_CACHES_PER_PREFIX="${KEEP_CACHES_PER_PREFIX:-1}"
KEEP_APK_ARTIFACTS="${KEEP_APK_ARTIFACTS:-2}"
KEEP_VERIFY_ARTIFACTS="${KEEP_VERIFY_ARTIFACTS:-3}"

cache_usage_json() {
  gh api "repos/${REPO}/actions/cache/usage"
}

list_caches_json() {
  gh api --paginate --slurp "repos/${REPO}/actions/caches?per_page=100"
}

list_artifacts_json() {
  gh api --paginate --slurp "repos/${REPO}/actions/artifacts?per_page=100"
}

BEFORE_CACHE_USAGE="$(cache_usage_json)"
CACHES_PAGES="$(list_caches_json)"
ARTIFACTS_PAGES="$(list_artifacts_json)"

PLAN_FILE="$(mktemp)"
trap 'rm -f "$PLAN_FILE"' EXIT

python3 - "$KEEP_CACHES_PER_PREFIX" "$KEEP_APK_ARTIFACTS" "$KEEP_VERIFY_ARTIFACTS" \
  "$BEFORE_CACHE_USAGE" "$CACHES_PAGES" "$ARTIFACTS_PAGES" > "$PLAN_FILE" <<'PY'
import json
import sys
from collections import defaultdict

keep_caches = int(sys.argv[1])
keep_apk = int(sys.argv[2])
keep_verify = int(sys.argv[3])
before_usage = json.loads(sys.argv[4])
caches_pages = json.loads(sys.argv[5])
artifacts_pages = json.loads(sys.argv[6])

caches = []
for page in caches_pages:
    caches.extend(page.get("actions_caches", []))

artifacts = []
for page in artifacts_pages:
    for item in page.get("artifacts", []):
        if not item.get("expired", False):
            artifacts.append(item)

KNOWN_PREFIXES = (
    "gradle-home-v1",
    "gradle-transforms-v1",
    "gradle-dependencies-v1",
    "gradle-wrapper-zips-v1",
    "gradle-kotlin-dsl-v1",
    "gradle-groovy-dsl-v1",
    "gradle-instrumented-jars-v1",
)

def cache_group(key: str) -> str:
    if key.startswith("gradle-home-v1|"):
        return "gradle-home-v1"
    for prefix in KNOWN_PREFIXES[1:]:
        if key.startswith(prefix + "-"):
            return prefix
    if "-pnpm-store-" in key:
        return "pnpm-store"
    if "-" in key:
        return key.rsplit("-", 1)[0]
    return key

def artifact_group(name: str) -> str:
    if name.startswith("hydroread-apk-"):
        return "hydroread-apk"
    if name == "verify-unit-test-reports":
        return "verify-unit-test-reports"
    if name == "verify-lint-reports":
        return "verify-lint-reports"
    return name

def artifact_limit(group: str) -> int:
    if group == "hydroread-apk":
        return keep_apk
    if group in ("verify-unit-test-reports", "verify-lint-reports"):
        return keep_verify
    return keep_verify

grouped_caches = defaultdict(list)
for c in caches:
    grouped_caches[cache_group(c.get("key", ""))].append(c)

del_caches = []
for group, items in sorted(grouped_caches.items()):
    items.sort(key=lambda x: (x.get("last_accessed_at") or "", x.get("created_at") or ""), reverse=True)
    for item in items[keep_caches:]:
        del_caches.append((item["id"], item.get("size_in_bytes", 0), group, item.get("key", "")))

grouped_artifacts = defaultdict(list)
for a in artifacts:
    grouped_artifacts[artifact_group(a.get("name", ""))].append(a)

del_artifacts = []
for group, items in sorted(grouped_artifacts.items()):
    items.sort(key=lambda x: x.get("created_at") or "", reverse=True)
    limit = artifact_limit(group)
    for item in items[limit:]:
        del_artifacts.append((item["id"], item.get("size_in_bytes", 0), group, item.get("name", "")))

def fmt_mb(b: int) -> str:
    return f"{b / (1024 * 1024):.2f} MiB"

before_art_bytes = sum(a.get("size_in_bytes", 0) for a in artifacts)
plan = {
    "before_cache_count": before_usage.get("active_caches_count", len(caches)),
    "before_cache_bytes": before_usage.get("active_caches_size_in_bytes", 0),
    "before_artifact_count": len(artifacts),
    "before_artifact_bytes": before_art_bytes,
    "delete_caches": del_caches,
    "delete_artifacts": del_artifacts,
}
print(json.dumps(plan))
print(
    f"Before: caches={plan['before_cache_count']} ({fmt_mb(plan['before_cache_bytes'])}), "
    f"artifacts={plan['before_artifact_count']} ({fmt_mb(plan['before_artifact_bytes'])})",
    file=sys.stderr,
)
print(
    f"Planned deletes: caches={len(del_caches)} ({fmt_mb(sum(x[1] for x in del_caches))}), "
    f"artifacts={len(del_artifacts)} ({fmt_mb(sum(x[1] for x in del_artifacts))})",
    file=sys.stderr,
)
PY

DEL_CACHE_COUNT=0
DEL_CACHE_BYTES=0
DEL_ARTIFACT_COUNT=0
DEL_ARTIFACT_BYTES=0
FAIL_COUNT=0

while IFS=$'\t' read -r kind id size group label; do
  if [ "$DRY_RUN" -eq 1 ]; then
    echo "[dry-run] delete ${kind} id=${id} group=${group} size=${size} label=${label}"
    if [ "$kind" = "cache" ]; then
      DEL_CACHE_COUNT=$((DEL_CACHE_COUNT + 1))
      DEL_CACHE_BYTES=$((DEL_CACHE_BYTES + size))
    else
      DEL_ARTIFACT_COUNT=$((DEL_ARTIFACT_COUNT + 1))
      DEL_ARTIFACT_BYTES=$((DEL_ARTIFACT_BYTES + size))
    fi
    continue
  fi

  if [ "$kind" = "cache" ]; then
    endpoint="repos/${REPO}/actions/caches/${id}"
  else
    endpoint="repos/${REPO}/actions/artifacts/${id}"
  fi

  if err="$(gh api -X DELETE "$endpoint" 2>&1)"; then
    if [ "$kind" = "cache" ]; then
      DEL_CACHE_COUNT=$((DEL_CACHE_COUNT + 1))
      DEL_CACHE_BYTES=$((DEL_CACHE_BYTES + size))
    else
      DEL_ARTIFACT_COUNT=$((DEL_ARTIFACT_COUNT + 1))
      DEL_ARTIFACT_BYTES=$((DEL_ARTIFACT_BYTES + size))
    fi
  elif echo "$err" | grep -qi "404"; then
    echo "[skip] ${kind} id=${id} already deleted"
  else
    echo "[warn] failed to delete ${kind} id=${id}: ${err}" >&2
    FAIL_COUNT=$((FAIL_COUNT + 1))
  fi
done < <(python3 - "$PLAN_FILE" <<'PY'
import json, sys
plan = json.load(open(sys.argv[1]))
for cid, size, group, key in plan["delete_caches"]:
    print(f"cache\t{cid}\t{size}\t{group}\t{key}")
for aid, size, group, name in plan["delete_artifacts"]:
    print(f"artifact\t{aid}\t{size}\t{group}\t{name}")
PY
)

if [ "$DRY_RUN" -eq 1 ]; then
  SUMMARY="$(python3 - "$PLAN_FILE" "$DEL_CACHE_COUNT" "$DEL_CACHE_BYTES" "$DEL_ARTIFACT_COUNT" "$DEL_ARTIFACT_BYTES" <<'PY'
import json, sys
p = json.load(open(sys.argv[1]))
dc, db, da, dab = map(int, sys.argv[2:6])
def mb(x): return f"{x / (1024 * 1024):.2f} MiB"
print(f"[dry-run] Would delete {dc} caches ({mb(db)}) and {da} artifacts ({mb(dab)}).")
print(f"[dry-run] Estimated remaining: {p['before_cache_count'] - dc} caches ({mb(max(0, p['before_cache_bytes'] - db))}), {p['before_artifact_count'] - da} artifacts ({mb(max(0, p['before_artifact_bytes'] - dab))}).")
PY
)"
  echo "$SUMMARY"
  exit 0
fi

AFTER_CACHE_USAGE="$(cache_usage_json)"
AFTER_ARTIFACTS_PAGES="$(list_artifacts_json)"

SUMMARY="$(python3 - "$PLAN_FILE" "$AFTER_CACHE_USAGE" "$AFTER_ARTIFACTS_PAGES" \
  "$DEL_CACHE_COUNT" "$DEL_CACHE_BYTES" "$DEL_ARTIFACT_COUNT" "$DEL_ARTIFACT_BYTES" "$FAIL_COUNT" <<'PY'
import json, sys
before = json.load(open(sys.argv[1]))
after_cache = json.loads(sys.argv[2])
after_pages = json.loads(sys.argv[3])
dc, db, da, dab, fails = map(int, sys.argv[4:9])
after_artifacts = [
    a for p in after_pages for a in p.get("artifacts", []) if not a.get("expired", False)
]
def mb(x): return f"{x / (1024 * 1024):.2f} MiB"
lines = [
    "### GitHub Actions Storage Cleanup",
    "",
    f"- **Caches**: {before['before_cache_count']} ({mb(before['before_cache_bytes'])}) → "
    f"{after_cache.get('active_caches_count', 0)} ({mb(after_cache.get('active_caches_size_in_bytes', 0))}) "
    f"(deleted {dc}, {mb(db)})",
    f"- **Artifacts**: {before['before_artifact_count']} ({mb(before['before_artifact_bytes'])}) → "
    f"{len(after_artifacts)} ({mb(sum(a.get('size_in_bytes', 0) for a in after_artifacts))}) "
    f"(deleted {da}, {mb(dab)})",
]
if fails:
    lines.append(f"- **Warnings**: {fails} delete request(s) failed")
print("\n".join(lines))
PY
)"
echo "$SUMMARY"
if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
  {
    echo "$SUMMARY"
    echo ""
  } >> "$GITHUB_STEP_SUMMARY"
fi

if [ "$FAIL_COUNT" -gt 0 ]; then
  exit 1
fi
