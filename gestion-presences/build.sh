#!/bin/sh
# Compile et construit presences.jar (JDK 17 ou plus requis)
set -e
rm -rf out && mkdir out
javac -encoding UTF-8 -d out $(find src -name '*.java')
printf 'Main-Class: presences.Main\n' > manifest.txt
jar cfm presences.jar manifest.txt -C out .
echo "OK : presences.jar construit. Lancez ./lancer.sh"
