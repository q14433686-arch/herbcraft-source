#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
MODE="${1:---source}"

case "$MODE" in
  --source|--built) ;;
  *)
    echo "Usage: $0 [--source|--built]" >&2
    exit 2
    ;;
esac

run_check() {
  local check="$1"
  local output
  local status
  local detail

  printf '\n==> %s\n' "$check"
  if output="$(python3 "$check" 2>&1)"; then
    printf '%s\n' "$output"
    return 0
  else
    status=$?
    printf '%s\n' "$output"
    detail="$(printf '%s\n' "$output" | tail -n 3 | tr '\n' ' ' | sed 's/%/%25/g; s/::/%3A%3A/g')"
    echo "::error title=CI validation failed::$check exited with $status: $detail"
    if [[ -n "${GITHUB_STEP_SUMMARY:-}" ]]; then
      {
        printf '### Failed validation: `%s`\n\n' "$check"
        printf '%s\n' '```text'
        printf '%s\n' "$output" | tail -n 20
        printf '%s\n' '```'
      } >> "$GITHUB_STEP_SUMMARY"
    fi
    return "$status"
  fi
}

run_check scripts/check_module_versions.py
run_check scripts/check_lang_diff.py

for check in scripts/validate_*.py; do
  case "$MODE:$check" in
    --source:scripts/validate_animal_food_tags.py|\
    --source:scripts/validate_item_textures.py|\
    --source:scripts/validate_catalyst_mixin.py|\
    --source:scripts/validate_nature_jade.py|\
    --source:scripts/validate_potion_body_state_projection.py|\
    --source:scripts/validate_potion_relation_and_catalyst_semantics.py)
      printf '\n==> SKIP %s (requires a Gradle build or vanilla client cache)\n' "$check"
      continue
      ;;
  esac

  run_check "$check"
done

if [[ "$MODE" == "--source" ]]; then
  printf '\nAll source/resource validation checks passed.\n'
else
  printf '\nAll source, resource, and built-artifact validation checks passed.\n'
fi
