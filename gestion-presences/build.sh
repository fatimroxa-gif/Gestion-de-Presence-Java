#!/bin/sh
# Compile le projet et fabrique le JAR autonome Présence USJL avec son pilote MySQL.
set -e
cd "$(dirname "$0")/.."
mvn -q clean package -DskipTests
echo "OK : gestion-presences/target/presence-usjl.jar construit."
