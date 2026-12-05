#!/usr/bin/env bash
# Writes the body of the release notes (Markdown) to stdout.
#   release-notes.sh <version> [previous-tag]
# 1. The CHANGELOG.md section "## [<version>]", or "## [Unreleased]" when that section does not exist yet.
# 2. The commits since the previous release tag, grouped by Conventional Commit type.
# 3. A compare link (when GITHUB_REPOSITORY is set).
# Needs full git history and tags (checkout with fetch-depth: 0).
set -euo pipefail

version="${1:?usage: release-notes.sh <version> [previous-tag]}"
root="$(git rev-parse --show-toplevel)"
prev="${2:-$(git describe --tags --abbrev=0 --match 'v[0-9]*' HEAD 2>/dev/null || true)}"

# --- 1. CHANGELOG section
section() {
  awk -v want="$1" '
    /^## \[/ { if (on) exit; on = (index($0, "## [" want "]") == 1); next }
    on { print }
  ' "$root/CHANGELOG.md" 2>/dev/null | sed -e :a -e '/^\n*$/{$d;N;ba' -e '}'
}
body="$(section "$version")"
source_label="$version"
if [ -z "${body//[[:space:]]/}" ]; then
  body="$(section Unreleased)"
  source_label="Unreleased"
fi
if [ -n "${body//[[:space:]]/}" ]; then
  echo "## What is new"
  echo
  echo "<!-- from CHANGELOG.md [$source_label] -->"
  # Demote the Keep a Changelog headings (### Added) one level.
  printf '%s\n' "$body" | sed 's/^### /#### /'
  echo
fi

# --- 2. Commits by type
range="HEAD"
[ -n "$prev" ] && range="$prev..HEAD"
mapfile -t subjects < <(git log --no-merges --pretty='%s (%h)' "$range" | head -n 200)
if [ "${#subjects[@]}" -gt 0 ]; then
  declare -A groups=([feat]="" [fix]="" [perf]="" [other]="")
  for s in "${subjects[@]}"; do
    if [[ "$s" =~ ^(feat|fix|perf)(\([^\)]*\))?!?:[[:space:]]*(.*)$ ]]; then
      groups[${BASH_REMATCH[1]}]+="- ${BASH_REMATCH[3]}"$'\n'
    elif [[ "$s" =~ ^(docs|ci|chore|refactor|build|style|test)(\([^\)]*\))?!?:[[:space:]]*(.*)$ ]]; then
      groups[other]+="- ${BASH_REMATCH[1]}: ${BASH_REMATCH[3]}"$'\n'
    else
      groups[other]+="- $s"$'\n'
    fi
  done
  echo "## Changes${prev:+ since $prev}"
  echo
  print_group() { [ -n "${groups[$1]}" ] && { echo "### $2"; echo; printf '%s\n' "${groups[$1]}"; } || true; }
  print_group feat "Features"
  print_group fix "Fixes"
  print_group perf "Performance"
  print_group other "Maintenance and other"
fi

# --- 3. Compare link
if [ -n "$prev" ] && [ -n "${GITHUB_REPOSITORY:-}" ]; then
  echo "**Full changelog:** https://github.com/$GITHUB_REPOSITORY/compare/$prev...v$version"
fi
