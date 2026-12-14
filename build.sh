#!/bin/bash
# 1DM+ 动态配色模块构建脚本（无 Gradle，直接用 SDK build-tools）
set -euo pipefail

BASE=/root/workspace/1dm
MOD=$BASE/module
BUILD=$BASE/build
OUT=$BUILD/out
AJAR=$BUILD/sdk/android-12/android.jar
JAVAJAR=$BUILD/sdk/android-36/android.jar
BT=$BUILD/sdk/android-14
A2=/usr/bin/aapt2
LIBX=$BUILD/libs/x/classes
KS=$BUILD/dsh.jks

rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex" "$OUT/res-compiled"

echo "== 1. 编译资源"
"$A2" compile --dir "$MOD/res" -o "$OUT/res.zip"

echo "== 2. 链接 APK + 生成 R.java"
"$A2" link \
  -o "$OUT/unsigned.apk" \
  -I "$AJAR" \
  --manifest "$MOD/AndroidManifest.xml" \
  --java "$OUT/gen" \
  --min-sdk-version 29 \
  --target-sdk-version 34 \
  "$OUT/res.zip"

echo "== 3. javac"
find "$MOD/src" -name '*.java' > "$OUT/sources.txt"
echo "$OUT/gen/io/github/freesol916/idmtheme/R.java" >> "$OUT/sources.txt"
javac --release 11 -Xlint:-options -nowarn \
  -cp "$JAVAJAR:$LIBX" \
  -d "$OUT/classes" \
  @"$OUT/sources.txt"

echo "== 4. d8"
java -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 --release --min-api 29 \
  --lib "$JAVAJAR" --lib "$LIBX" \
  --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class')

echo "== 5. 组装 APK"
cp "$OUT/unsigned.apk" "$OUT/unsigned2.apk"
cd "$OUT"
rm -f unsigned2.apk
cp unsigned.apk merged.apk
(cd "$OUT/dex" && zip -q -X ../merged.apk classes.dex)
(cd "$MOD" && zip -q -X -r "$OUT/merged.apk" META-INF/xposed)

echo "== 6. 对齐 + 签名"
if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -alias dsh -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass dshmodule -keypass dshmodule \
    -dname "CN=DSH, OU=Module, O=DSH, L=CN, C=CN" >/dev/null 2>&1
fi
/usr/bin/zipalign -f -p 4 merged.apk aligned.apk
/usr/bin/apksigner sign --ks "$KS" --ks-pass pass:dshmodule --key-pass pass:dshmodule \
  --out "$BASE/idmtheme-signed.apk" aligned.apk
/usr/bin/apksigner verify --print-certs "$BASE/idmtheme-signed.apk" | head -3
echo "== OK: $BASE/idmtheme-signed.apk"
ls -l "$BASE/idmtheme-signed.apk"
