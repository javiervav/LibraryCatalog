#!/usr/bin/env bash
# Usage: guard-paths.sh allow|deny <path-prefix>...
# Reads the PreToolUse JSON from stdin; blocks Write/Edit outside (allow) or
# inside (deny) the given project-relative prefixes. Exit code 2 = block.
mode="$1"; shift
file=$(python3 -c 'import sys,json; print(json.load(sys.stdin).get("tool_input",{}).get("file_path",""))')
[ -z "$file" ] && exit 0
root="${CLAUDE_PROJECT_DIR:-$PWD}"
rel="${file#"$root"/}"
hit=1
for p in "$@"; do
  case "$rel" in "$p"|"$p"/*) hit=0 ;; esac
done
if [ "$mode" = "allow" ] && [ "$hit" -ne 0 ]; then
  echo "Blocked: this role may only write in: $*" >&2; exit 2
fi
if [ "$mode" = "deny" ] && [ "$hit" -eq 0 ]; then
  echo "Blocked: this role may not write in: $*" >&2; exit 2
fi
exit 0
