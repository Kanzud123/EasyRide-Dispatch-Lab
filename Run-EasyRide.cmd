@echo off
setlocal
cd /d "%~dp0"
set "EASYRIDE_JAVA=java"
if exist "%ProgramFiles%\Java\jdk-17\bin\java.exe" set "EASYRIDE_JAVA=%ProgramFiles%\Java\jdk-17\bin\java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "EASYRIDE_JAVA=%JAVA_HOME%\bin\java.exe"
"%EASYRIDE_JAVA%" -cp "dist\easyride-dispatch-lab.jar;lib\*" easyride.Main
if errorlevel 1 pause
endlocal
