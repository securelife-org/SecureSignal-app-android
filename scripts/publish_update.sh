#!/usr/bin/env bash
set -euo pipefail

REPO_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$REPO_DIR"

# Default: bump versionCode + build + atomic publish + verify in one command.
BUMP_HOTFIX=true
BUILD_FIRST=true

for arg in "$@"; do
  case "$arg" in
    --no-bump)  BUMP_HOTFIX=false ;;
    --no-build) BUILD_FIRST=false ;;
    --bump)     BUMP_HOTFIX=true ;;
    --build)    BUILD_FIRST=true ;;
    *)
      echo "Usage: $0 [--no-bump] [--no-build]" >&2
      exit 1
      ;;
  esac
done

if [[ "$BUMP_HOTFIX" == "true" ]]; then
  python3 - <<'PY'
from pathlib import Path
import re

p = Path('app/build.gradle.kts')
s = p.read_text()
m = re.search(r'^val currentHotfixVersion = (\d+)$', s, flags=re.MULTILINE)
if not m:
    raise SystemExit("Could not find 'val currentHotfixVersion = <N>' in app/build.gradle.kts")
old_v = int(m.group(1))
if old_v >= 89:
    raise SystemExit(f"currentHotfixVersion={old_v} reached max slot (89); bump canonicalVersionCode instead.")
new_v = old_v + 1
s = s[:m.start(1)] + str(new_v) + s[m.end(1):]
p.write_text(s)
print(f"[publish] Bumped currentHotfixVersion: {old_v} -> {new_v}")
PY
fi

if [[ "$BUILD_FIRST" == "true" ]]; then
  echo "[publish] Building playProdRelease APK..."
  rm -f app/build/outputs/apk/playProd/release/SecureSignal-*-arm64-v8a.apk
  ./gradlew :Signal-Android:assemblePlayProdRelease --console=plain
fi

RELEASE_DIR="app/build/outputs/apk/playProd/release"
META_FILE="$RELEASE_DIR/output-metadata.json"
APK_FILE="$(ls -1 "$RELEASE_DIR"/SecureSignal-*-arm64-v8a.apk | head -n 1)"

if [[ ! -f "$META_FILE" || ! -f "$APK_FILE" ]]; then
  echo "[publish] ERROR: Missing $META_FILE or release APK." >&2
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
