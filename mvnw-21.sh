#!/bin/bash
# Helper: compila y ejecuta el backend usando Java 21
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@21/21.0.10/libexec/openjdk.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH

echo "Usando Java: $(java -version 2>&1 | head -1)"

cd "$(dirname "$0")"

case "$1" in
  compile)
    mvn compile
    ;;
  run)
    mvn spring-boot:run
    ;;
  build)
    mvn clean package -DskipTests
    ;;
  test)
    mvn test
    ;;
  *)
    echo "Uso: ./mvnw-21.sh [compile|run|build|test]"
    ;;
esac
