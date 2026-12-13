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

printf '==> scripts/check_module_versions.py\n'
python3 scripts/check_module_versions.py
printf '\n==> scripts/check_lang_diff.py\n'
python3 scripts/check_lang_diff.py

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

  printf '\n==> %s\n' "$check"
  python3 "$check"
done

if [[ "$MODE" == "--source" ]]; then
  printf '\nAll source/resource validation checks passed.\n'
else
  printf '\nAll source, resource, and built-artifact validation checks passed.\n'
fi
