#!/usr/bin/env bash
# Build aspectall-<version>.jar without ForgeGradle.
#
# Required on the classpath (not redistributed here):
#   forge.jar           - Minecraft Forge 1.7.10 (deobfuscated / GTNH dev jar)
#   tc.jar              - Thaumcraft 4.2.3.5
#   unimixins.jar       - GTNH UniMixins (SpongePowered Mixin)
#   ari.jar             - GTNH AspectRecipeIndex (mix-in target)
#
# Put them in ./libs, or point LIBS at the directory that holds them.
set -euo pipefail
cd "$(dirname "$0")"

VERSION="1.0.0"
LIBS="${LIBS:-libs}"
[ -d "$LIBS" ] || LIBS="C:/atlib"

OUT="build/classes"

# `jar` is often missing from PATH (only the javac/java shims are installed); derive it from
# the running JDK. Override with JAR=/path/to/jar if needed.
if [ -z "${JAR:-}" ]; then
  if command -v jar >/dev/null 2>&1; then
    JAR="jar"
  elif [ -x "${JAVA_HOME:-}/bin/jar" ]; then
    JAR="$JAVA_HOME/bin/jar"
  else
    JDK_HOME="$(java -XshowSettings:properties -version 2>&1 \
      | sed -n 's/^ *java.home = //p' | head -1 | sed 's#\\#/#g')"
    JAR="$JDK_HOME/bin/jar"
  fi
fi

rm -rf "$OUT"
mkdir -p "$OUT"

# Everything (stubs + sources) is compiled in one javac run against the stub classes,
# so the real Minecraft classes are never needed at compile time. Stubs are not shipped.
#
# javac arguments go through an @argfile: on Windows the classpath separator is ';',
# which the shell would otherwise eat.
{
  echo "-cp $OUT;$(ls "$LIBS"/*.jar | sed 's#/#\\#g' | paste -sd';' -)"
  echo "-encoding UTF-8"
  echo "-nowarn"
  echo "-proc:none"
  echo "--release 8"
  echo "-d $OUT"
  find stubs src -name '*.java'
} > build/args.txt

javac "@build/args.txt"

# Remove stub classes so they do not end up in the jar.
rm -rf "$OUT/net"

"$JAR" cfm "aspectall-$VERSION.jar" build/manifest.txt -C "$OUT" . -C resources .

echo "built aspectall-$VERSION.jar"
