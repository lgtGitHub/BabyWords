#!/usr/bin/env bash
set -euo pipefail

TOOLS="${BABYWORDS_TOOLS:-/d/1219/tools}"
JDK="${JDK_HOME:-$TOOLS/jdk-17}"
SDK="${ANDROID_HOME:-$TOOLS/android-sdk}"
BT=$SDK/build-tools/34.0.0
AJAR=$SDK/platforms/android-34/android.jar

ROOT="$(cd "$(dirname "$0")" && pwd)"
OUT="$ROOT/build"
DIST="$ROOT/dist"

rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/tools" "$DIST"

if [ ! -f "$ROOT/res/mipmap-mdpi/ic_launcher.png" ]; then
    echo "[0/7] 生成启动图标 PNG"
    "$JDK/bin/javac.exe" -d "$OUT/tools" "$ROOT/scripts/IconGen.java"
    "$JDK/bin/java.exe" -cp "$OUT/tools" IconGen "$(cygpath -w "$ROOT/res")"
fi

echo "[1/7] 编译资源 (aapt2 compile)"
"$BT/aapt2.exe" compile --dir "$(cygpath -w "$ROOT/res")" -o "$(cygpath -w "$OUT/res.zip")"

echo "[2/7] 链接资源 (aapt2 link)"
"$BT/aapt2.exe" link -o "$(cygpath -w "$OUT/base.apk")" \
    -I "$(cygpath -w "$AJAR")" \
    --manifest "$(cygpath -w "$ROOT/AndroidManifest.xml")" \
    --java "$(cygpath -w "$OUT/gen")" \
    "$(cygpath -w "$OUT/res.zip")"

echo "[3/7] 编译 Java (javac)"
find "$ROOT/src" "$OUT/gen" -name "*.java" | while IFS= read -r f; do cygpath -w "$f"; done > "$OUT/sources.txt"
"$JDK/bin/javac.exe" -encoding UTF-8 -source 1.8 -target 1.8 \
    -bootclasspath "$(cygpath -w "$AJAR")" \
    -d "$(cygpath -w "$OUT/classes")" "@$OUT/sources.txt"

echo "[4/7] 生成 dex (d8)"
find "$OUT/classes" -name "*.class" > "$OUT/classes.txt"
"$JDK/bin/java.exe" -cp "$(cygpath -w "$BT/lib/d8.jar")" com.android.tools.r8.D8 \
    --release --lib "$(cygpath -w "$AJAR")" --min-api 21 \
    --output "$(cygpath -w "$OUT")" $(while IFS= read -r f; do cygpath -w "$f"; done < "$OUT/classes.txt")

echo "[5/7] 合并 dex 到 APK"
"$JDK/bin/javac.exe" -d "$(cygpath -w "$OUT/tools")" "$ROOT/scripts/AddToZip.java"
"$JDK/bin/java.exe" -cp "$(cygpath -w "$OUT/tools")" AddToZip \
    "$(cygpath -w "$OUT/base.apk")" "$(cygpath -w "$OUT/classes.dex")" classes.dex "$(cygpath -w "$OUT/merged.apk")"

echo "[6/7] zipalign 对齐"
"$BT/zipalign.exe" -f 4 "$(cygpath -w "$OUT/merged.apk")" "$(cygpath -w "$OUT/aligned.apk")"

echo "[7/7] 生成签名"
KS_PASS="${BABYWORDS_KEYSTORE_PASS:-}"
if [ -z "$KS_PASS" ]; then
    echo "错误: 请先设置环境变量 BABYWORDS_KEYSTORE_PASS(签名密钥不随仓库分发)" >&2
    exit 1
fi
KS="$ROOT/release.keystore"
if [ ! -f "$KS" ]; then
    "$JDK/bin/keytool.exe" -genkeypair -keystore "$(cygpath -w "$KS")" \
        -storepass "$KS_PASS" -keypass "$KS_PASS" \
        -alias babywords -keyalg RSA -keysize 2048 -validity 10950 \
        -dname "CN=BabyWords,O=Family"
fi
"$JDK/bin/java.exe" -cp "$(cygpath -w "$BT/lib/apksigner.jar")" com.android.apksigner.ApkSignerTool sign \
    --ks "$(cygpath -w "$KS")" --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" \
    --out "$(cygpath -w "$DIST/BabyWords-v1.4.apk")" "$(cygpath -w "$OUT/aligned.apk")"

"$JDK/bin/java.exe" -cp "$(cygpath -w "$BT/lib/apksigner.jar")" com.android.apksigner.ApkSignerTool verify \
    --print-certs "$(cygpath -w "$DIST/BabyWords-v1.4.apk")" | head -5

echo ""
echo "构建完成: $DIST/BabyWords-v1.4.apk"
