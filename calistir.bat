@echo off
REM Derler ve grafik arayuzu baslatir.
cd /d "%~dp0"
javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 goto :eof
java -cp out CpuSchedulerSimulator %*
