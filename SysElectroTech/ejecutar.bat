@echo off
cd /d "%~dp0"
if not exist "target\SysElectroTech-1.0-SNAPSHOT.jar" (
  echo No se encontro el archivo ejecutable.
  echo Generando el proyecto con Maven...
  call mvn -DskipTests package
)
java -jar "target\SysElectroTech-1.0-SNAPSHOT.jar"
pause
