#!/usr/bin/env bash
set -euo pipefail

REPO_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$REPO_DIR"

BUILD_FIRST=false
if [[ "${1:-}" == "--build" ]]; then
  BUILD_FIRST=true
fi

if [[ "$BUILD_FIRST" == "true" ]]; then
  echo "[publish] Building playProdRelease APK..."
  ./gradlew :Signal-Android:assemblePlayProdRelease --console=plain
fi

RELEASE_DIR="app/build/outputs/apk/playProd/release"
META_FILE="$RELEASE_DIR/output-metadata.json"
APK_FILE="$(ls -1 "$RELEASE_DIR"/SecureSignal-*-arm64-v8a.apk | head -n 1)"

if [[ ! -f "$META_FILE" || ! -f "$APK_FILE" ]]; then
  echo "[publish] ERROR: Missing $META_FILE or release APK. Run with --build first." >&2
  exit 1
fi

VERSION_CODE="$(python3 -c "import json; d=json.load(open('$META_FILE')); print(d['elements'][0]['versionCode'])")"
VERSION_NAME="$(python3 -c "import json; d=json.load(open('$META_FILE')); print(d['elements'][0]['versionName'])")"
SHA256="$(sha256sum "$APK_FILE" | awk '{print $1}')"
PUBLIC_BASE="https://homelab-1.tailefcb89.ts.net:10000/updates"
LXC_HOST="${UPDATES_LXC_HOST:-root@192.168.100.71}"
SSH_KEY="${UPDATES_SSH_KEY:-$HOME/.ssh/updates_deploy_ed25519}"

TMP_JSON="$(mktemp)"
trap 'rm -f "$TMP_JSON"' EXIT
cat > "$TMP_JSON" <<JSON
{
  "versionCode": ${VERSION_CODE},
  "versionName": "${VERSION_NAME}",
  "sha256": "${SHA256}",
  "apkUrl": "${PUBLIC_BASE}/release.apk"
}
JSON

echo "[publish] Uploading release.apk (${VERSION_NAME} / ${VERSION_CODE}, sha256=${SHA256})..."
scp -i "$SSH_KEY" -o BatchMode=yes "$APK_FILE" "${LXC_HOST}:/var/www/updates/release.apk.tmp"
scp -i "$SSH_KEY" -o BatchMode=yes "$TMP_JSON" "${LXC_HOST}:/var/www/updates/latest.json.tmp"
ssh -i "$SSH_KEY" -o BatchMode=yes "$LXC_HOST" \
  "chmod 644 /var/www/updates/release.apk.tmp /var/www/updates/latest.json.tmp && mv -f /var/www/updates/release.apk.tmp /var/www/updates/release.apk && mv -f /var/www/updates/latest.json.tmp /var/www/updates/latest.json"

echo "[publish] Verifying public HTTPS endpoint..."
curl -fsS "${PUBLIC_BASE}/latest.json"
echo ""
echo "[publish] Done!"
