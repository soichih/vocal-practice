#!/usr/bin/env bash
# Builds vocal-practice.apk: the prebuilt Android shell (android/base) plus the files in assets/.
# Needs python3, zipalign and apksigner. Signing key: KEYSTORE and KEYSTORE_PASS_FILE.
# Android only updates an installed app when the key is the same, so never lose the key.
set -euo pipefail
cd "$(dirname "$0")"
: "${KEYSTORE:?path to the signing keystore}" "${KEYSTORE_PASS_FILE:?file holding its password}"
OUT=${1:-vocal-practice.apk}
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
python3 - "$TMP/raw.apk" <<'PY'
import sys, zipfile, pathlib
stored = {'.mp3', '.png', '.arsc'}  # already compressed, or read in place by Android
with zipfile.ZipFile(sys.argv[1], 'w') as z:
    for root, prefix in (('android/base', ''), ('assets', 'assets/')):
        for f in sorted(p for p in pathlib.Path(root).rglob('*') if p.is_file()):
            info = zipfile.ZipInfo(prefix + f.relative_to(root).as_posix(), (1980, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_STORED if f.suffix in stored else zipfile.ZIP_DEFLATED
            z.writestr(info, f.read_bytes())
PY
zipalign -f -p 4 "$TMP/raw.apk" "$TMP/aligned.apk"
apksigner sign --ks "$KEYSTORE" --ks-pass "file:$KEYSTORE_PASS_FILE" --out "$OUT" "$TMP/aligned.apk"
rm -f "$OUT.idsig"
apksigner verify --verbose "$OUT" | head -4
