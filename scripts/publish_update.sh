#!/usr/bin/env bash
set -euo pipefail

REPO_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$REPO_DIR"

# Default: bump versionCode + build + upload APK (R2 if configured, else Proxmox) + atomic latest.json + verify.
BUMP_HOTFIX=true
BUILD_FIRST=true
CHANGELOG_NOTES=()

while [[ $# -gt 0 ]]; do
  case "$1" in
    --no-bump)  BUMP_HOTFIX=false; shift ;;
    --no-build) BUILD_FIRST=false; shift ;;
    --bump)     BUMP_HOTFIX=true; shift ;;
    --build)    BUILD_FIRST=true; shift ;;
    --note)
      CHANGELOG_NOTES+=("$2")
      shift 2
      ;;
    *)
      echo "Usage: $0 [--no-bump] [--no-build] [--note \"Change 1\" --note \"Change 2\"]" >&2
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
R2_ENV="${R2_ENV_FILE:-$HOME/.config/securesignal-r2.env}"

if [[ ${#CHANGELOG_NOTES[@]} -eq 0 ]]; then
  LAST_MSG="$(git log -1 --pretty=%s 2>/dev/null || echo "Performance and security improvements")"
  CHANGELOG_NOTES=("$LAST_MSG")
fi

if [[ -f "$R2_ENV" ]]; then
  # shellcheck disable=SC1090
  set -a
  source "$R2_ENV"
  set +a
  APK_URL="${R2_PUBLIC_BASE%/}/release.apk"
  echo "[publish] Uploading release.apk to Cloudflare R2 (${VERSION_NAME} / ${VERSION_CODE}, sha256=${SHA256})..."
  python3 "$REPO_DIR/scripts/r2_upload.py" "$APK_FILE" "release.apk" "application/vnd.android.package-archive"
else
  APK_URL="${PUBLIC_BASE}/release.apk"
  echo "[publish] Uploading release.apk to Proxmox LXC (${VERSION_NAME} / ${VERSION_CODE}, sha256=${SHA256})..."
  scp -i "$SSH_KEY" -o BatchMode=yes "$APK_FILE" "${LXC_HOST}:/var/www/updates/release.apk.tmp"
  ssh -i "$SSH_KEY" -o BatchMode=yes "$LXC_HOST" \
    "chmod 644 /var/www/updates/release.apk.tmp && mv -f /var/www/updates/release.apk.tmp /var/www/updates/release.apk"
fi

TMP_JSON="$(mktemp)"
trap 'rm -f "$TMP_JSON"' EXIT
python3 - "$VERSION_CODE" "$VERSION_NAME" "$SHA256" "$APK_URL" "$TMP_JSON" "${CHANGELOG_NOTES[@]}" <<'PY'
import json, sys
version_code = int(sys.argv[1])
version_name = sys.argv[2]
sha256 = sys.argv[3]
apk_url = sys.argv[4]
out_path = sys.argv[5]
changelog = sys.argv[6:]
payload = {
    "versionCode": version_code,
    "versionName": version_name,
    "sha256": sha256,
    "apkUrl": apk_url,
    "changelog": changelog,
}
with open(out_path, "w") as f:
    json.dump(payload, f, indent=2)
    f.write("\n")
PY

echo "[publish] Updating latest.json on Proxmox LXC..."
scp -i "$SSH_KEY" -o BatchMode=yes "$TMP_JSON" "${LXC_HOST}:/var/www/updates/latest.json.tmp"
ssh -i "$SSH_KEY" -o BatchMode=yes "$LXC_HOST" \
  "chmod 644 /var/www/updates/latest.json.tmp && mv -f /var/www/updates/latest.json.tmp /var/www/updates/latest.json"

echo "[publish] Verifying public HTTPS endpoints..."
curl -fsS "${PUBLIC_BASE}/latest.json"
echo ""
curl -fsSI "$APK_URL" | grep -iE '^(HTTP/|content-length:|content-type:)'
echo "[publish] Done!"
