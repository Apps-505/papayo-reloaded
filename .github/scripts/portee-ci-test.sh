#!/usr/bin/env bash
# Vérifie portee-ci.sh sur des exemples. Lancé par la CI avant de s'en servir.
set -euo pipefail
cd "$(dirname "$0")"
K=shared/src/commonMain/kotlin/com/leclaude/papayooreloaded
echecs=0

# verifie <code> <base> <fichier>...
verifie() {
  local attendu="code=$1 base=$2"
  shift 2
  local obtenu
  obtenu=$(printf '%s\n' "$@" | ./portee-ci.sh | paste -sd' ')
  if [ "$obtenu" != "$attendu" ]; then
    echo "::error::$* : attendu « $attendu », obtenu « $obtenu »"
    echecs=1
  fi
}

verifie true true ''
verifie false false README.md docs/REGLES.md docs/adr/0001-android-natif.md .github/ISSUE_TEMPLATE/bug_report.yml
verifie true false docs/adr/template.md
verifie true false docs/GUIDE.md .github/pull_request_template.md .claude/skills/migration-room/SKILL.md
verifie true true .claude/settings.json "$K/data/db/Entities.kt"
verifie true false docs/REGLES.md "$K/feature/game/GameScreen.kt"
verifie true false web/worker/worker.js web/smoke/package.json kotlin-js-store/wasm/yarn.lock
verifie true false "$K/ui/theme/Theme.kt" app/src/test/snapshots/a.png
verifie true true "$K/ui/icons/PlayerIcons.kt"
verifie true true "$K/feature/game/GameScreen.kt" "$K/data/db/Entities.kt"
verifie true true shared/schemas/x/7.json
verifie true true domain/src/commonMain/kotlin/com/leclaude/papayooreloaded/domain/rules/GameEngine.kt
verifie true true gradle/libs.versions.toml
verifie true true .github/workflows/android.yml
verifie true true app/src/androidTest/java/T.kt
verifie true true nouveau-module/README.txt

[ "$echecs" = 0 ] && echo "portee-ci.sh : OK"
exit "$echecs"
