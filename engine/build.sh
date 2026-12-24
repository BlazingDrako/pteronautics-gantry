#!/bin/bash
# Rebuilds engine/engine.jar. Needs a Java 17 JDK in JAVA_HOME and Python 3. Set OR_SRC to an OpenRocket checkout already built with
# `./gradlew :core:classes`, and OR_CP to its core runtime classpath.
set -euo pipefail
cd "$(dirname "$0")"; T=$(mktemp -d); trap 'rm -rf "$T"' EXIT; mkdir "$T/c"; CORE="$OR_SRC/core"
"$JAVA_HOME/bin/javac" --release 17 -cp "$OR_CP" -d "$T/c" $(find src -name '*.java')
"$JAVA_HOME/bin/java" -cp "$T/c:$OR_CP" pteronautics.gantry.Export "$CORE/build/resources/main/datafiles/thrustcurves/initial_motors.db" "$T/motors.ser" "$T/plugins.txt"
JARS=(); for n in guice-[0-9] guava-[0-9] failureaccess logback-core logback-classic slf4j-api gson obj- jakarta.inject aopalliance; do J=$(tr ':' '\n' <<<"$OR_CP" | grep -E "/$n[^/]*\.jar$" | head -1); [ -n "$J" ] || { echo "missing $n"; exit 1; }; JARS+=("$J"); done
python3 pack.py engine.jar "$T/c" "$CORE/build/classes/java/main" "$CORE/build/resources/main" "$T/motors.ser" "$T/plugins.txt" "$CORE/src/main/resources/datafiles/examples" "${JARS[@]}"
