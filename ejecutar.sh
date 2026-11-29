#!/bin/sh
# Compila y ejecuta los experimentos con un unico comando: ./ejecutar.sh
# -XX:-UseTLAB y un heap fijo grande hacen que la medicion de memoria sea precisa
# (sin ellos, Java reserva memoria a bloques y las cantidades pequenas salen a 0).
set -e
javac *.java
java -XX:-UseTLAB -XX:+UseSerialGC -Xms1g -Xmx1g -Xmn512m Main
