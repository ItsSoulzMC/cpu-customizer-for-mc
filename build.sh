#!/bin/sh
# Braucht JDK 25 und git. Holt die Sodium-API und baut die jar.
set -e
[ -d sodium ] || git clone -q --depth 1 -b mc26.4-0.9.4 https://github.com/CaffeineMC/sodium
rm -rf out && mkdir out
javac --release 25 -implicit:none -sourcepath stubs:sodium/common/src/api/java -d out src/main/java/de/soulzmc/cpucustomizer/*.java
cp -r src/main/resources/. out/
jar --create --file cpu-customizer-1.0.0-beta+26.4.1.jar -C out .
