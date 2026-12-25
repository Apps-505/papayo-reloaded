#!/usr/bin/env bash
# Joue la partie sur l'iPhone simulé déjà démarré. En cas d'échec, un seul second essai, sans redémarrer le simulateur :
# il se bloque parfois. Le premier échec reste signalé, car il peut révéler un vrai défaut. Usage : iphone.sh <site>
set -uo pipefail

node run.mjs iphone "$1" && exit 0

for image in iphone-*.png; do
    [ -e "$image" ] && mv "$image" "essai-1-$image"
done
echo "Premier essai en échec, second essai sur le même simulateur"
pkill -9 -x safaridriver
pkill -9 -f com.apple.WebDriver
xcrun simctl terminate "$UDID" com.apple.mobilesafari
sleep 5

WEBDRIVER_PORT=4445 node run.mjs iphone "$1" || exit 1
message="iPhone : réussi au second essai seulement. Lire l'échec du premier dans le journal avant de conclure."
echo "::warning::$message"
echo "⚠️ $message" >> "$GITHUB_STEP_SUMMARY"
