#!/usr/bin/env bash
# Version helper for the release workflow. Run from anywhere inside the repository.
#   release-version.sh validate <version>   exit 0 if <version> is accepted (1.2.3, 1.2.3-beta, 1.2.3-rc.2)
#   release-version.sh code <version>       print the Android version code for <version>
#   release-version.sh check <version>      validate, then require a code higher than every existing v* tag
#   release-version.sh app-id               print porto.applicationId; exit 3 if it is a placeholder
#
# Version code = MAJOR*1000000 + MINOR*10000 + PATCH*100 + STAGE
#   STAGE: stable 99; alpha.N = N; beta.N = 30+N; rc.N = 60+N (N = 1..29, default 1).
# So 0.9.1-beta = 90131, 0.9.1 = 90199, 1.0.0-rc.1 = 1000061, 1.0.0 = 1000099. Same version, same code, every time.
set -euo pipefail

SEMVER='^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)(-(alpha|beta|rc)(\.([1-9][0-9]*))?)?$'

die() { echo "release-version: $*" >&2; exit 1; }

valid() { [[ "$1" =~ $SEMVER ]]; }

code_of() {
  local v="$1"
  valid "$v" || die "'$v' is not a valid version. Use 1.2.3 or 1.2.3-alpha|beta|rc[.N] (for example 0.9.1-beta, 1.0.0-rc.2)."
  local major="${BASH_REMATCH[1]}" minor="${BASH_REMATCH[2]}" patch="${BASH_REMATCH[3]}"
  local label="${BASH_REMATCH[5]:-}" n="${BASH_REMATCH[7]:-1}" stage
  [ "$major" -le 2099 ] || die "major version $major is too large for a version code (max 2099)"
  [ "$minor" -le 99 ] && [ "$patch" -le 99 ] || die "minor and patch must be 99 or less (got $minor.$patch)"
  [ "$n" -le 29 ] || die "pre-release number $n is too large (max 29)"
  case "$label" in
    "")    stage=99 ;;
    alpha) stage=$n ;;
    beta)  stage=$((30 + n)) ;;
    rc)    stage=$((60 + n)) ;;
  esac
  echo $((major * 1000000 + minor * 10000 + patch * 100 + stage))
}

cmd="${1:-}"
case "$cmd" in
  validate)
    valid "${2:-}" || die "'${2:-}' is not a valid version (expected 1.2.3 or 1.2.3-alpha|beta|rc[.N])"
    ;;
  code)
    code_of "${2:-}"
    ;;
  check)
    v="${2:-}"
    new="$(code_of "$v")"
    max=0
    while IFS= read -r tag; do
      other="${tag#v}"
      [ "$other" = "$v" ] && die "tag v$v already exists. Choose a new version."
      valid "$other" || continue
      c="$(code_of "$other")"
      [ "$c" -gt "$max" ] && max="$c"
    done < <(git tag --list 'v[0-9]*')
    if [ "$new" -le "$max" ]; then
      die "version code $new for $v is not higher than the highest released code $max; Android would refuse the update. Choose a higher version."
    fi
    echo "$new"
    ;;
  app-id)
    root="$(git rev-parse --show-toplevel)"
    id="$(grep '^porto.applicationId=' "$root/android/gradle.properties" | cut -d= -f2)"
    [ -n "$id" ] || die "porto.applicationId is missing in android/gradle.properties"
    echo "$id"
    case "$id" in
      com.example.*|org.yourname.*|*.yourname.*) exit 3 ;;
    esac
    ;;
  *)
    sed -n '2,11p' "$0" >&2
    exit 2
    ;;
esac
