#!/bin/bash
# Compila OfiGo sin Gradle (el entorno no tiene acceso a Maven/SDK):
# aapt (recursos) + javac (R) + kotlinc (código) + dx (DEX) + zipalign + apksigner.
set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)/app/src/main"
OUT="${OUT:-$(cd "$(dirname "$0")/.." && pwd)/build-local}"
AJ="${ANDROID_JAR:-$ANDROID_HOME/platforms/android-34/android.jar}"
KC="${KOTLINC_HOME:?Define KOTLINC_HOME (Kotlin 1.9.24)}"
VERSION_CODE=${VERSION_CODE:-2}
VERSION_NAME=${VERSION_NAME:-1.1}
rm -rf $OUT/gen $OUT/classes $OUT/apk; mkdir -p $OUT/gen $OUT/classes $OUT/apk
sed 's#<manifest xmlns:android="http://schemas.android.com/apk/res/android">#<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.ofigo.app">#' $ROOT/AndroidManifest.xml > $OUT/AndroidManifest.xml
aapt package -f -m -J $OUT/gen -M $OUT/AndroidManifest.xml -S $ROOT/res -A $ROOT/assets -I $AJ \
  --min-sdk-version 24 --target-sdk-version 34 --version-code $VERSION_CODE --version-name $VERSION_NAME \
  -F $OUT/apk/res.apk
javac -nowarn --release 8 -cp $AJ -d $OUT/classes $(find $OUT/gen -name '*.java') 2>&1 | grep -v "^warning\|^Picked up\|bootstrap" || true
$KC/bin/kotlinc $(find $ROOT/java -name '*.kt') -cp $AJ:$OUT/classes -d $OUT/classes \
  -jvm-target 1.8 -Xlambdas=class -Xsam-conversions=class -no-reflect -nowarn 2>&1 | grep -v "^Picked up" || true
test -f $OUT/classes/com/ofigo/app/OfiGoApp.class || { echo "KOTLIN COMPILE FAILED"; exit 1; }
if [ "$1" == "--check" ]; then echo "compile ok"; exit 0; fi
rm -rf $OUT/stdlib $OUT/stdlib.jar && mkdir -p $OUT/stdlib && (cd $OUT/stdlib && unzip -q $KC/lib/kotlin-stdlib.jar && rm -rf META-INF/versions META-INF/*.kotlin_module module-info.class)
(cd $OUT/stdlib && zip -qr ../stdlib.jar .)
# ProGuard elimina de la biblioteca estándar de Kotlin lo que la app no usa (como hace R8 en Gradle).
cat > $OUT/shrink.pro <<PRO
-injars $OUT/classes
-injars $OUT/stdlib.jar(!META-INF/**)
-outjars $OUT/app-shrunk.jar
-libraryjars $AJ
-dontobfuscate
-dontoptimize
-dontwarn
-dontnote
-keep class com.ofigo.** { *; }
PRO
rm -f $OUT/app-shrunk.jar
proguard @$OUT/shrink.pro 2>&1 | grep -iE "error|warning: there" | head -10
dalvik-exchange --dex --min-sdk-version=24 --output=$OUT/apk/classes.dex $OUT/app-shrunk.jar 2>&1 | grep -v "^Picked up" | head -20
cp $OUT/apk/res.apk $OUT/apk/unsigned.apk
(cd $OUT/apk && aapt add -k unsigned.apk classes.dex >/dev/null)
zipalign -f -p 4 $OUT/apk/unsigned.apk $OUT/apk/aligned.apk
if [ ! -f $OUT/debug.keystore ]; then
  keytool -genkeypair -keystore $OUT/debug.keystore -storepass android -keypass android -alias androiddebugkey \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=OfiGo Debug,O=UTXJ,C=MX" 2>&1 | grep -v "^Picked up" || true
fi
apksigner sign --ks $OUT/debug.keystore --ks-pass pass:android --key-pass pass:android --out $OUT/OfiGo.apk $OUT/apk/aligned.apk 2>&1 | grep -v "^Picked up" || true
apksigner verify --verbose $OUT/OfiGo.apk 2>&1 | grep -v "^Picked up" | head -5
ls -la $OUT/OfiGo.apk
