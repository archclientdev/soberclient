#!/usr/bin/env bash
# ============================================================================
#  SoberClient open build — one-time dependency setup
#  Downloads (from official sources):
#    * Minecraft 1.21.11 client jar (Mojang piston-data)
#    * Fabric intermediary mappings for 1.21.11 (FabricMC maven)
#    * libraries: gson, slf4j, jna(+platform), lwjgl core set, fastutil,
#      fabric-loader, sponge-mixin, mixinextras, asm
#    * Fabric API for 1.21.11 (Modrinth) + its nested module jars
#  Then remaps the client jar to intermediary and applies Fabric API's merged
#  access wideners with tools/AwApply.java.
#  After this script succeeds run:  ./gradlew build   (or scripts/build.sh)
# ============================================================================
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

MINECRAFT_VERSION="1.21.11"
M2="https://repo.maven.apache.org/maven2"
FABRIC="https://maven.fabricmc.net"
MODRINTH="https://api.modrinth.com/v2/project/fabric-api/version?game_versions=%5B%221.21.11%22%5D&loaders=%5B%22fabric%22%5D"

mkdir -p libs fa-jars dl minecraft tools dl

dl() { if [ ! -f "$2" ]; then echo "downloading $(basename "$2")"; curl -sL --retry 3 -m 600 -o "$2" "$1"; fi }

JDK_OK=$(command -v javac || true)
if [ -z "$JDK_OK" ]; then echo "JDK 21 with javac is required" >&2; exit 1; fi

echo "== maven libraries =="
dl "$M2/com/google/code/gson/gson/2.13.2/gson-2.13.2.jar"                              libs/gson-2.13.2.jar
dl "$M2/org/slf4j/slf4j-api/2.0.17/slf4j-api-2.0.17.jar"                               libs/slf4j-api-2.0.17.jar
dl "$M2/net/java/dev/jna/jna/5.17.0/jna-5.17.0.jar"                                    libs/jna-5.17.0.jar
dl "$M2/net/java/dev/jna/jna-platform/5.17.0/jna-platform-5.17.0.jar"                  libs/jna-platform-5.17.0.jar
dl "$M2/org/lwjgl/lwjgl/3.3.3/lwjgl-3.3.3.jar"                                        libs/lwjgl-3.3.3.jar
dl "$M2/org/lwjgl/lwjgl-glfw/3.3.3/lwjgl-glfw-3.3.3.jar"                              libs/lwjgl-glfw-3.3.3.jar
dl "$M2/org/lwjgl/lwjgl-openal/3.3.3/lwjgl-openal-3.3.3.jar"                          libs/lwjgl-openal-3.3.3.jar
dl "$M2/org/lwjgl/lwjgl-opengl/3.3.3/lwjgl-opengl-3.3.3.jar"                          libs/lwjgl-opengl-3.3.3.jar
dl "$M2/org/lwjgl/lwjgl-stb/3.3.3/lwjgl-stb-3.3.3.jar"                                libs/lwjgl-stb-3.3.3.jar
dl "$M2/org/lwjgl/lwjgl-freetype/3.3.3/lwjgl-freetype-3.3.3.jar"                      libs/lwjgl-freetype-3.3.3.jar
dl "$M2/org/lwjgl/lwjgl-tinyfd/3.3.3/lwjgl-tinyfd-3.3.3.jar"                          libs/lwjgl-tinyfd-3.3.3.jar
dl "$M2/org/lwjgl/lwjgl-jemalloc/3.3.3/lwjgl-jemalloc-3.3.3.jar"                      libs/lwjgl-jemalloc-3.3.3.jar
dl "$M2/it/unimi/dsi/fastutil/8.5.18/fastutil-8.5.18.jar"                             libs/fastutil-8.5.18.jar
dl "$M2/org/apache/commons/commons-lang3/3.19.0/commons-lang3-3.19.0.jar"             libs/commons-lang3-3.19.0.jar
dl "$M2/commons-io/commons-io/2.20.0/commons-io-2.20.0.jar"                           libs/commons-io-2.20.0.jar
dl "$M2/com/google/guava/guava/33.5.0-jre/guava-33.5.0-jre.jar"                       libs/guava-33.5.0-jre.jar
dl "$M2/org/joml/joml/1.10.8/joml-1.10.8.jar"                                         libs/joml-1.10.8.jar
dl "$M2/org/apache/logging/log4j/log4j-api/2.25.2/log4j-api-2.25.2.jar"               libs/log4j-api-2.25.2.jar
dl "$M2/org/apache/logging/log4j/log4j-core/2.25.2/log4j-core-2.25.2.jar"             libs/log4j-core-2.25.2.jar
dl "$M2/io/netty/netty-buffer/4.2.7.Final/netty-buffer-4.2.7.Final.jar"               libs/netty-buffer-4.2.7.Final.jar
dl "$M2/io/netty/netty-common/4.2.7.Final/netty-common-4.2.7.Final.jar"               libs/netty-common-4.2.7.Final.jar
dl "$M2/org/jetbrains/annotations/26.0.2/annotations-26.0.2.jar"                      libs/annotations-26.0.2.jar
dl "$M2/org/jspecify/jspecify/1.0.0/jspecify-1.0.0.jar"                               libs/jspecify-1.0.0.jar
dl "$M2/org/ow2/asm/asm/9.7.1/asm-9.7.1.jar"                                          libs/asm.jar
dl "$M2/org/ow2/asm/asm-tree/9.7.1/asm-tree-9.7.1.jar"                                libs/asm-tree.jar
dl "$M2/org/ow2/asm/asm-commons/9.7.1/asm-commons-9.7.1.jar"                          libs/asm-commons.jar
dl "$M2/org/ow2/asm/asm-analysis/9.7.1/asm-analysis-9.7.1.jar"                        libs/asm-analysis.jar
dl "$M2/org/ow2/asm/asm-util/9.7.1/asm-util-9.7.1.jar"                                libs/asm-util.jar
dl "$M2/io/github/llamalad7/mixinextras-fabric/0.5.0/mixinextras-fabric-0.5.0.jar"    libs/mixinextras-fabric.jar
dl "$FABRIC/net/fabricmc/sponge-mixin/0.17.5+mixin.0.8.7/sponge-mixin-0.17.5+mixin.0.8.7.jar" libs/sponge-mixin.jar
dl "$FABRIC/net/fabricmc/fabric-loader/0.18.2/fabric-loader-0.18.2.jar"               libs/fabric-loader.jar
cp libs/mixinextras-fabric.jar fa-jars/ 2>/dev/null || true

echo "== tiny-remapper =="
dl "$FABRIC/net/fabricmc/tiny-remapper/0.10.4/tiny-remapper-0.10.4-fat.jar" tools/tiny-remapper-fat.jar

echo "== Minecraft $MINECRAFT_VERSION client jar =="
CLIENT_URL=$(curl -sL "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json" | python3 -c "
import json,sys
d = json.load(sys.stdin)
for v in d['versions']:
    if v['id'] == '$MINECRAFT_VERSION':
        print(v['url']); break
" | head -1)
CLIENT_JAR_URL=$(curl -sL "$CLIENT_URL" | python3 -c "
import json,sys
d = json.load(sys.stdin)
print(d['downloads']['client']['url'])
")
dl "$CLIENT_JAR_URL" dl/client.jar

echo "== intermediary mappings =="
dl "$FABRIC/net/fabricmc/intermediary/$MINECRAFT_VERSION/intermediary-$MINECRAFT_VERSION-v2.jar" dl/intermediary.jar
unzip -p dl/intermediary.jar mappings/mappings.tiny > tools/intermediary-mappings.tiny

if [ ! -f minecraft/mc-intermediary.jar ]; then
  echo "== remapping client jar (official -> intermediary) =="
  java -jar tools/tiny-remapper-fat.jar dl/client.jar minecraft/mc-intermediary.jar tools/intermediary-mappings.tiny official intermediary
fi

echo "== fabric-api (nested jars + access wideners) =="
FA_URL=$(curl -sL "$MODRINTH" | python3 -c "
import json,sys
vers = json.load(sys.stdin)
v = next(x for x in vers if any(f['primary'] for f in x['files']))
print(next(f['url'] for f in v['files'] if f['primary']))
")
dl "$FA_URL" dl/fabric-api.jar
if [ ! -f fa-jars/.done ]; then
  python3 - <<'PYEOF'
import zipfile, os
z = zipfile.ZipFile('dl/fabric-api.jar')
os.makedirs('fa-jars', exist_ok=True)
for n in z.namelist():
    if n.startswith('META-INF/jars/') and n.endswith('.jar'):
        open(f"fa-jars/{n.split('/')[-1]}", 'wb').write(z.read(n))
open('fa-jars/.done', 'w').write('ok')
PYEOF
fi
# fabric-api nested jars must also be on the compile classpath → copy into libs
cp fa-jars/*.jar libs/ 2>/dev/null || true

echo "== merging fabric-api access wideners =="
python3 tools/merge_aw.py fa-jars fabric-api-merged.aw

echo "== applying access wideners to the minecraft jar =="
javac -cp "libs/asm.jar:libs/asm-tree.jar:libs/asm-commons.jar:libs/asm-analysis.jar:libs/asm-util.jar" -d build/awout tools/AwApply.java
java -cp "build/awout:libs/asm.jar:libs/asm-tree.jar:libs/asm-commons.jar:libs/asm-analysis.jar:libs/asm-util.jar" \
     AwApply minecraft/mc-intermediary.jar minecraft/mc-intermediary-aw.jar fabric-api-merged.aw

echo "== setup complete — run ./gradlew build or scripts/build.sh =="
