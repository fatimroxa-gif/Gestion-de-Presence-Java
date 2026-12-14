#!/bin/sh
# Lance les tests fonctionnels (24 vérifications)
cd "$(dirname "$0")" && java -cp out presences.tests.TestsFonctionnels
