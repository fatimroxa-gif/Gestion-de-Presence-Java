#!/bin/sh
# Lance les vérifications fonctionnelles avec le pilote SQLite chargé par Maven.
cd "$(dirname "$0")/.." && mvn -q compile exec:java -Dexec.mainClass=presences.tests.TestsFonctionnels
