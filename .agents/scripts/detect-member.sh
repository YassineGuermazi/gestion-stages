#!/usr/bin/env sh
# Cross-platform POSIX shell fallback to detect Yassine, Mahdi, or Youssef via GitHub/Git.

set -eu

SCRIPT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
AGENTS_DIR="$(CDPATH= cd -- "$SCRIPT_DIR/.." && pwd)"
REPO_ROOT="$(CDPATH= cd -- "$AGENTS_DIR/.." && pwd)"

MODE="human"
SET_VAL=""
while [ "$#" -gt 0 ]; do
  case "$1" in
    --hook) MODE="hook" ;;
    --json) MODE="json" ;;
    --check) MODE="check" ;;
    --set)
      MODE="set"
      shift
      SET_VAL="${1:-}"
      ;;
  esac
  shift
done

git_cfg() {
  git -C "$REPO_ROOT" config "$@" 2>/dev/null || true
}

match_member() {
  raw="$(printf '%s' "$1" | tr '[:upper:]' '[:lower:]')"
  compact="$(printf '%s' "$raw" | tr -cd 'a-z0-9')"
  case "$compact" in
    *yassineguermazi*|yassine|guermazi|*yassine*|*guermazi*)
      printf 'yassine'
      ;;
    *mahdizouari*|mahdi|zouari|*mahdi*|*zouari*)
      printf 'mahdi'
      ;;
    *yousseftrabelsii*|*yousseftrabelsi*|youssef|trabelsi|*youssef*|*trabelsi*)
      printf 'youssef'
      ;;
    *)
      printf ''
      ;;
  esac
}

if [ "$MODE" = "set" ]; then
  if [ "$SET_VAL" = "clear" ] || [ "$SET_VAL" = "unset" ]; then
    git -C "$REPO_ROOT" config --local --unset gestion-stages.member 2>/dev/null || true
    printf 'Cleared local member override.\n'
    exit 0
  fi
  m="$(match_member "$SET_VAL")"
  if [ -z "$m" ]; then
    printf 'Unknown member: %s (expected yassine, mahdi, or youssef)\n' "$SET_VAL" >&2
    exit 1
  fi
  git -C "$REPO_ROOT" config --local gestion-stages.member "$m"
  printf 'Local team member pinned to: %s\n' "$m"
  exit 0
fi

read_gh_hosts() {
  for f in "${GH_CONFIG_DIR:-}/hosts.yml" "${XDG_CONFIG_HOME:-$HOME/.config}/gh/hosts.yml"; do
    if [ -n "$f" ] && [ -r "$f" ]; then
      awk '
        /^github\.com:/ { in_gh=1; next }
        in_gh && /^[^[:space:]#]/ { in_gh=0 }
        in_gh && /^[[:space:]]+user:[[:space:]]*/ {
          sub(/^[[:space:]]+user:[[:space:]]*/, "");
          gsub(/["\047]/, "");
          print $1;
          exit
        }
      ' "$f" 2>/dev/null || true
      return
    fi
  done
}

LOCAL_OVERRIDE="$(git_cfg --local --get gestion-stages.member)"
GH_USER="$(read_gh_hosts)"
GIT_GH_USER="$(git_cfg --get github.user)"
GIT_EMAIL="$(git_cfg --get user.email)"
GIT_NAME="$(git_cfg --get user.name)"
BRANCH="$(git -C "$REPO_ROOT" rev-parse --abbrev-ref HEAD 2>/dev/null || true)"

MEMBER_ID=""
SOURCE=""
MATCHED_VAL=""

for pair in \
  "env_override|${GESTION_STAGES_MEMBER:-}" \
  "git_local_override|$LOCAL_OVERRIDE" \
  "github_cli_hosts|$GH_USER" \
  "env_github_actor|${GITHUB_USER:-${GITHUB_ACTOR:-}}" \
  "git_github_user|$GIT_GH_USER" \
  "git_user_email|$GIT_EMAIL" \
  "git_user_name|$GIT_NAME"
do
  s="${pair%%|*}"
  v="${pair#*|}"
  if [ -n "$v" ] && [ -z "$MEMBER_ID" ]; then
    hit="$(match_member "$v")"
    if [ -n "$hit" ]; then
      MEMBER_ID="$hit"
      SOURCE="$s"
      MATCHED_VAL="$v"
    fi
  fi
done

NAME=""
GITHUB=""
ROLE=""
LABEL=""
PROFILE=""
case "$MEMBER_ID" in
  yassine)
    NAME="Yassine Guermazi"
    GITHUB="YassineGuermazi"
    ROLE="Metier, Persistance, Securite Core & Docker"
    LABEL="yassine-guermazi-core-docker"
    PROFILE=".agents/members/yassine.md"
    ;;
  mahdi)
    NAME="Mahdi Zouari"
    GITHUB="mahdizouari"
    ROLE="SSR & Interface Web (Spring MVC, Thymeleaf, CSRF)"
    LABEL="mahdi-zouari-ssr"
    PROFILE=".agents/members/mahdi.md"
    ;;
  youssef)
    NAME="Youssef Trabelsi"
    GITHUB="yousseftrabelsii"
    ROLE="API REST, JWT & CSR Angular"
    LABEL="youssef-trabelsi-rest-csr"
    PROFILE=".agents/members/youssef.md"
    ;;
esac

json_escape() {
  printf '%s' "$1" | sed 's/\\/\\\\/g; s/"/\\"/g'
}

if [ "$MODE" = "hook" ]; then
  if [ -n "$MEMBER_ID" ]; then
    MSG="[Team Identity Auto-Detected]\\nActive developer: $NAME (@$GITHUB) - Role: $ROLE\\nDetected via: $SOURCE ($(json_escape "$MATCHED_VAL"))\\nCurrent Git branch: $(json_escape "$BRANCH")\\nRead $PROFILE before planning or editing code. Never commit directly to main or develop."
  else
    MSG="[Team Identity Not Auto-Detected]\\nCould not match local Git/GitHub config to Yassine (@YassineGuermazi), Mahdi (@mahdizouari), or Youssef (@yousseftrabelsii). Ask the user who they are and suggest running: sh .agents/scripts/detect-member.sh --set <yassine|mahdi|youssef>"
  fi
  printf '{"injectSteps":[{"systemMessage":{"systemMessage":"%s"}}]}\n' "$MSG"
  exit 0
fi

if [ "$MODE" = "json" ]; then
  if [ -n "$MEMBER_ID" ]; then
    printf '{"detected":true,"member":{"id":"%s","name":"%s","github":"%s","role":"%s","githubLabel":"%s","profileFile":"%s"},"detection":{"source":"%s","matchedValue":"%s"},"environment":{"currentBranch":"%s"}}\n' \
      "$MEMBER_ID" "$NAME" "$GITHUB" "$ROLE" "$LABEL" "$PROFILE" "$SOURCE" "$(json_escape "$MATCHED_VAL")" "$(json_escape "$BRANCH")"
  else
    printf '{"detected":false,"member":null,"detection":{"source":null,"matchedValue":null},"environment":{"currentBranch":"%s","gitUserName":"%s","gitUserEmail":"%s"}}\n' \
      "$(json_escape "$BRANCH")" "$(json_escape "$GIT_NAME")" "$(json_escape "$GIT_EMAIL")"
  fi
  exit 0
fi

printf '=== gestion-stages - Team Member Detection ===\n'
if [ -n "$MEMBER_ID" ]; then
  printf 'Developer  : %s (@%s)\n' "$NAME" "$GITHUB"
  printf 'Role       : %s\n' "$ROLE"
  printf 'Label      : %s\n' "$LABEL"
  printf 'Detected by: %s (%s)\n' "$SOURCE" "$MATCHED_VAL"
  printf 'Branch     : %s\n' "$BRANCH"
  printf 'Profile    : %s\n' "$PROFILE"
else
  printf 'Developer  : UNKNOWN (not matched from Git/GitHub)\n'
  printf 'git name   : %s\n' "${GIT_NAME:-<unset>}"
  printf 'git email  : %s\n' "${GIT_EMAIL:-<unset>}"
  printf 'Run: sh .agents/scripts/detect-member.sh --set <yassine|mahdi|youssef>\n'
fi
