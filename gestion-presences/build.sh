#!/bin/sh
# Compile le projet et fabrique un JAR autonome avec le pilote SQLite.
set -e
cd "$(dirname "$0")/.."
mvn -q clean package -DskipTests
echo "OK : gestion-presences/target/presences.jar construit."
