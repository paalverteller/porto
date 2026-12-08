#!/usr/bin/env bash
# porto-patch: 38
# Release helper: finds the highest released tag, proposes the next version, checks it and starts the manual
# "Android release" workflow (which creates the tag v<version> and the GitHub Release). Run from anywhere in the repo.
#   bash tools/release.sh                        # latest tag and the next versions
#   bash tools/release.sh beta                   # next beta of the same base (0.9.1-beta -> 0.9.1-beta.2)
#   bash tools/release.sh patch|minor|major      # bump, keep the label (0.9.1-beta -> 0.9.2-beta, 0.10.0-beta, 1.0.0-beta)
#   bash tools/release.sh alpha|beta|rc|stable   # move to that stage (0.9.1-beta -> 0.9.1-rc, 0.9.1)
#   bash tools/release.sh 0.9.2-beta             # an exact version
# Options: --dry-run (build and check only, no tag, no release), --yes (no question).
# Needs the GitHub CLI (gh), a clean main that equals origin/main, and the repository secrets from docs/SIGNING.md.
set -euo pipefail
cd "$(dirname "$0")/.."

VER=android/scripts/release-version.sh
RE='^([0-9]+)\.([0-9]+)\.([0-9]+)(-(alpha|beta|rc)(\.([0-9]+))?)?$'

die() { echo "FAIL: $*" >&2; exit 1; }
[ -d .git ] && [ -f "$VER" ] || die "this does not look like the Porto repository"

# Prints "<code> <version>" of the highest released tag; nothing when there is none.
latest() {
  local best_code=0 best="" tag v c
  while IFS= read -r tag; do
    v="${tag#v}"
    c="$(bash "$VER" code "$v" 2>/dev/null)" || continue
    if [ "$c" -gt "$best_code" ]; then best_code="$c"; best="$v"; fi
  done < <(git tag --list 'v[0-9]*')
  if [ -n "$best" ]; then echo "$best_code $best"; fi
  return 0
}

# next <bump> <current version>
next() {
  local bump="$1" cur="$2"
  [[ "$cur" =~ $RE ]] || die "cannot read version '$cur'"
  local major="${BASH_REMATCH[1]}" minor="${BASH_REMATCH[2]}" patch="${BASH_REMATCH[3]}"
  local label="${BASH_REMATCH[5]:-}" n="${BASH_REMATCH[7]:-1}"
  local suffix=""
  if [ -n "$label" ]; then suffix="-$label"; fi
  case "$bump" in
    patch) echo "$major.$minor.$((patch + 1))$suffix" ;;
    minor) echo "$major.$((minor + 1)).0$suffix" ;;
    major) echo "$((major + 1)).0.0$suffix" ;;
    alpha|beta|rc)
      if [ "$label" = "$bump" ]; then
        echo "$major.$minor.$patch-$bump.$((n + 1))"
      elif [ -z "$label" ]; then
        echo "$major.$minor.$((patch + 1))-$bump"
      else
        echo "$major.$minor.$patch-$bump"
      fi ;;
    stable)
      if [ -n "$label" ]; then echo "$major.$minor.$patch"; else echo "$major.$minor.$((patch + 1))"; fi ;;
    *) die "unknown bump '$bump'" ;;
  esac
}

ARG=""
DRY=false
YES=false
if [ $# -gt 0 ]; then ARG="$1"; shift; fi
for opt in "$@"; do
  case "$opt" in
    --dry-run) DRY=true ;;
    --yes) YES=true ;;
    *) die "unknown option '$opt'" ;;
  esac
done

git fetch --tags --quiet origin 2>/dev/null || echo "warning: could not fetch tags from origin; using the local ones" >&2
GOT="$(latest)"

if [ -z "$ARG" ]; then
  if [ -z "$GOT" ]; then
    echo "No release tags yet. Start with an exact version, for example: bash tools/release.sh 0.9.1-beta"
  else
    CUR="${GOT#* }"
    echo "Latest release: v$CUR (version code ${GOT%% *})"
    for b in patch minor major beta rc stable; do printf '  %-7s -> %s\n' "$b" "$(next "$b" "$CUR")"; done
  fi
  exit 0
fi

if [[ "$ARG" =~ $RE ]]; then
  VERSION="$ARG"
else
  [ -n "$GOT" ] || die "no release tags yet; give an exact version, for example 0.9.1-beta"
  VERSION="$(next "$ARG" "${GOT#* }")"
fi

CODE="$(bash "$VER" check "$VERSION")"
echo "Version: $VERSION (version code $CODE), tag v$VERSION"

[ "$(git rev-parse --abbrev-ref HEAD)" = "main" ] || die "switch to the main branch first"
[ -z "$(git status --porcelain)" ] || die "there are uncommitted changes; commit or stash them first"
git fetch --quiet origin main || die "cannot reach origin"
[ "$(git rev-parse HEAD)" = "$(git rev-parse origin/main)" ] || die "main differs from origin/main; push or pull first (the workflow builds origin/main)"

if ! command -v gh >/dev/null 2>&1; then
  echo "The GitHub CLI (gh) is not installed. Start it by hand instead:"
  echo "  GitHub > Actions > Android release > Run workflow > version: $VERSION$([ "$DRY" = true ] && echo ' > dry_run on')"
  exit 3
fi

if [ "$YES" != true ]; then
  read -r -p "Start release v$VERSION$([ "$DRY" = true ] && echo ' as a DRY RUN')? [y/N] " answer
  [ "$answer" = "y" ] || [ "$answer" = "Y" ] || die "cancelled"
fi

gh workflow run release.yml --ref main -f version="$VERSION" -f dry_run="$DRY"
echo "Started. Follow it with: gh run list --workflow release.yml --limit 3"
