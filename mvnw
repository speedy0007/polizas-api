#!/bin/sh
# Wrapper mínimo: descarga Maven la primera vez en ~/.m2/wrapper y lo ejecuta. Solo requiere Java 17+.
set -e
MVN_VERSION=3.9.9
DIR="$HOME/.m2/wrapper"
BASE="$DIR/apache-maven-$MVN_VERSION"
if [ ! -x "$BASE/bin/mvn" ]; then
  echo "Descargando Maven $MVN_VERSION (solo la primera vez)..."
  mkdir -p "$DIR"
  URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MVN_VERSION/apache-maven-$MVN_VERSION-bin.tar.gz"
  TMP="$DIR/maven-$MVN_VERSION.tar.gz"
  if command -v curl >/dev/null 2>&1; then curl -fsSL "$URL" -o "$TMP"; else wget -q "$URL" -O "$TMP"; fi
  tar -xzf "$TMP" -C "$DIR"
  rm -f "$TMP"
fi
exec "$BASE/bin/mvn" "$@"
