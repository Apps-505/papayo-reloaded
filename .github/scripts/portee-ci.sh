#!/usr/bin/env bash
# Dit ce que la CI doit vérifier, d'après les fichiers modifiés (un chemin par ligne sur l'entrée standard) :
#   code=false  documentation seule : ni compilation, ni test
#   base=false  rien qui touche la base de données : pas de tests sur émulateur
# Dans le doute, on teste : seuls les chemins listés ici sont ignorés, tout autre fichier (même nouveau) compte.
# Voir l'ADR 0022. Essai : .github/scripts/portee-ci-test.sh
set -euo pipefail

DOCUMENTATION='^([^/]+\.md|docs/.*|\.github/ISSUE_TEMPLATE/bug_report\.yml|tools/[^/]+/README\.md)$'

# Fichiers copiés du repo standards : ils ne se compilent pas, mais le job « build » vérifie qu'ils sont identiques à
# leur référence. Une PR qui les modifie doit donc le lancer, sans l'émulateur.
COPIES='^(\.claude/.*|\.github/(ISSUE_TEMPLATE/(config|feature_request)\.yml|pull_request_template\.md)|docs/adr/template\.md)$'

# Attention : ui/icons (tirage des icônes) et domain (règles) servent à la base, ils ne sont pas dans la liste.
KOTLIN='shared/src/[^/]+/kotlin/com/leclaude/papayooreloaded'
SANS_BASE="^(web/.*|kotlin-js-store/.*|app/src/test/.*|domain/src/commonTest/.*|shared/src/wasmJsMain/.*"
SANS_BASE+="|shared/src/commonMain/composeResources/.*|$KOTLIN/feature/.*|$KOTLIN/ui/(components|format|navigation|theme)/.*"
SANS_BASE+="|\.github/workflows/web\.yml)$"

fichiers=$(cat)
code=true
base=true
if [ -n "$fichiers" ]; then
  copies=$(grep -E "$COPIES" <<< "$fichiers" || true)
  code_modifie=$(grep -vE "$COPIES" <<< "$fichiers" | grep -vE "$DOCUMENTATION" || true)
  [ -n "$code_modifie$copies" ] || code=false
  if [ -z "$code_modifie" ] || ! grep -qvE "$SANS_BASE" <<< "$code_modifie"; then
    base=false
  fi
fi
echo "code=$code"
echo "base=$base"
