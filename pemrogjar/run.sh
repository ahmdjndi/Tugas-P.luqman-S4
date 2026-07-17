#!/usr/bin/env zsh
set -euo pipefail

ROOT_DIR=${0:A:h}
BUILD_DIR="$ROOT_DIR/build"
CLASS_DIR="$BUILD_DIR/classes"
DEPS_DIR="$ROOT_DIR/.deps"
WEBSOCKET_JAR="$DEPS_DIR/Java-WebSocket-1.5.6.jar"
WEBSOCKET_URL="https://repo1.maven.org/maven2/org/java-websocket/Java-WebSocket/1.5.6/Java-WebSocket-1.5.6.jar"
SLF4J_API_JAR="$DEPS_DIR/slf4j-api-2.0.16.jar"
SLF4J_API_URL="https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.16/slf4j-api-2.0.16.jar"
SLF4J_SIMPLE_JAR="$DEPS_DIR/slf4j-simple-2.0.16.jar"
SLF4J_SIMPLE_URL="https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.16/slf4j-simple-2.0.16.jar"
CLASSPATH="$CLASS_DIR:$WEBSOCKET_JAR:$SLF4J_API_JAR:$SLF4J_SIMPLE_JAR"

mkdir -p "$CLASS_DIR" "$DEPS_DIR"

if [[ ! -f "$WEBSOCKET_JAR" ]]; then
  echo "Downloading Java-WebSocket dependency..."
  curl -L "$WEBSOCKET_URL" -o "$WEBSOCKET_JAR"
fi

if [[ ! -f "$SLF4J_API_JAR" ]]; then
  echo "Downloading SLF4J API dependency..."
  curl -L "$SLF4J_API_URL" -o "$SLF4J_API_JAR"
fi

if [[ ! -f "$SLF4J_SIMPLE_JAR" ]]; then
  echo "Downloading SLF4J Simple dependency..."
  curl -L "$SLF4J_SIMPLE_URL" -o "$SLF4J_SIMPLE_JAR"
fi

find "$CLASS_DIR" -type f -delete 2>/dev/null || true
cp -R "$ROOT_DIR/src/main/resources/." "$CLASS_DIR/"

javac -cp "$WEBSOCKET_JAR" -d "$CLASS_DIR" $(find "$ROOT_DIR/src/main/java" -name '*.java')
java -cp "$CLASSPATH" app.WebSocketApp
