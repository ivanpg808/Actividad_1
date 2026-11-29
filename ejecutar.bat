@echo off
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo ERROR: no se encuentra "javac". Instala un JDK y anadelo al PATH.
    pause
    exit /b 1
)

echo Compilando...
if not exist out mkdir out
javac -d out src\Main.java src\algoritmos\*.java src\utilidades\*.java
if errorlevel 1 (
    echo ERROR: la compilacion ha fallado.
    pause
    exit /b 1
)

echo Ejecutando experimentos...
java -XX:-UseTLAB -XX:+UseSerialGC -Xms1g -Xmx1g -Xmn512m -cp out Main
pause
