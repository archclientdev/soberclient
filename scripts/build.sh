#!/usr/bin/env bash
# Compile the tree and package the mod jar (equivalent to ./gradlew build).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

OUT=build/classes
rm -rf "$OUT"
mkdir -p "$OUT" build/libs

CP="minecraft/mc-intermediary-aw.jar"
for j in libs/*.jar; do CP="$CP:$j"; done
CP="$CP:libs/sponge-mixin.jar:libs/fabric-loader.jar:libs/mixinextras-fabric.jar"

find src/main/java -name '*.java' > build/sources.txt
javac -nowarn -Xmaxerrs 10000 -encoding UTF-8 -proc:none -cp "$CP" -d "$OUT" @build/sources.txt

echo "compiled: $(find $OUT -name '*.class' | wc -l) classes"

# package jar
cat > build/MANIFEST.MF <<'MF'
Manifest-Version: 1.0
Fabric-Jar-Type: mod
MF
jar --create --file build/libs/soberclient-1.0.0.jar --manifest build/MANIFEST.MF \
    -C "$OUT" . \
    -C src/main/resources .
echo "built: build/libs/soberclient-1.0.0.jar"
