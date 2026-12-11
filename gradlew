#!/bin/sh
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar
JAVACMD="${JAVA_HOME:-java}/bin/java"
exec "$JAVACMD" "$@"
