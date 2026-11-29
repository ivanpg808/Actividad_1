#!/bin/sh
set -e
cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
    echo 'ERROR: no se encuentra "javac". Instala un JDK y anadelo al PATH.'
    exit 1
fi

echo "Compilando..."
mkdir -p out
javac -d out src/Main.java src/algoritmos/*.java src/utilidades/*.java

echo "Ejecutando experimentos..."
java -XX:-UseTLAB -XX:+UseSerialGC -Xms1g -Xmx1g -Xmn512m -cp out Main
