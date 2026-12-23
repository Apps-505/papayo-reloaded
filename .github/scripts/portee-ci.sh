#!/usr/bin/env bash
# Dit ce que la CI doit vérifier, d'après les fichiers modifiés (un chemin par ligne sur l'entrée standard) :
#   code=false  documentation seule : ni compilation, ni test
#   base=false  rien qui touche la base de données : pas de tests sur émulateur
# Dans le doute, on teste : seuls les chemins listés ici sont ignorés, tout autre fichier (même nouveau) compte.
# Voir l'ADR 0022. Essai : .github/scripts/portee-ci-test.sh
set -euo pipefail

DOCUMENTATION='^([^/]+\.md|docs/.*|\.github/(ISSUE_TEMPLATE/.*|pull_request_template\.md)|tools/[^/]+/README\.md)$'

# Attention : ui/icons (tirage des icônes) et domain (règles) servent à la base, ils ne sont pas dans la liste.
KOTLIN='shared/src/[^/]+/kotlin/com/leclaude/papayooreloaded'
SANS_BASE="^(web/.*|kotlin-js-store/.*|app/src/test/.*|domain/src/commonTest/.*|shared/src/wasmJsMain/.*"
SANS_BASE+="|shared/src/commonMain/composeResources/.*|$KOTLIN/feature/.*|$KOTLIN/ui/(components|format|navigation|theme)/.*"
SANS_BASE+="|\.github/workflows/web\.yml)$"

fichiers=$(cat)
code=true
base=true
if [ -n "$fichiers" ]; then
  code_modifie=$(grep -vE "$DOCUMENTATION" <<< "$fichiers" || true)
  if [ -z "$code_modifie" ]; then
    code=false
    base=false
  elif ! grep -qvE "$SANS_BASE" <<< "$code_modifie"; then
    base=false
  fi
fi
echo "code=$code"
echo "base=$base"
