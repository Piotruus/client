#!/bin/sh
# Kompiluje rdzeń moda (bez Minecrafta) i uruchamia testy. Wymaga Javy 21 z kompilatorem (JDK) – działa też na samym JRE z modułem jdk.compiler.
set -e
cd "$(dirname "$0")/.."
OUT="${TMPDIR:-/tmp}/flare-core-out"; rm -rf "$OUT"; mkdir -p "$OUT"
java -Dfile.encoding=UTF-8 -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -Xlint:all -d "$OUT" $(find src/main/java/pl/flare/core -name '*.java') $(find src/test/java -name '*.java')
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$OUT" pl.flare.core.CoreTests
