@echo off
javac -encoding UTF-8 -d "%~dp0..\build" -sourcepath "%~dp0..\src" "%~dp0..\src\CityCrossroads.java" || exit /b 1
java -cp "%~dp0..\build" CityCrossroads
